package com.__on_1_mentor_meet_labmetrix_internships_backend.config;

import java.util.Map;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.MapPropertySource;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CorsAndSecurityTest {

    private static final String FRONTEND = "https://mentormeet-frontend-three.vercel.app";
    private AnnotationConfigWebApplicationContext context;
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        context = new AnnotationConfigWebApplicationContext();
        context.setServletContext(new MockServletContext());
        context.getEnvironment().getPropertySources().addFirst(new MapPropertySource(
                "testCors", Map.of("app.cors.allowed-origins", FRONTEND + ",http://localhost:3000")));
        context.register(TestWebConfig.class);
        context.refresh();
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(context.getBean("springSecurityFilterChain", Filter.class))
                .build();
    }

    @AfterEach
    void cleanup() {
        if (context != null) context.close();
    }

    @Test
    void vercelMentorAndStudentPreflightAllowed() throws Exception {
        for (String role : new String[]{"mentor", "student"}) {
            mvc.perform(options("/api/v1/" + role + "/login")
                            .header("Origin", FRONTEND)
                            .header("Access-Control-Request-Method", "POST")
                            .header("Access-Control-Request-Headers", "content-type,authorization"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Access-Control-Allow-Origin", FRONTEND))
                    .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
        }
    }

    @Test
    void rejectsUntrustedOrigin() throws Exception {
        mvc.perform(options("/api/v1/mentor/login")
                        .header("Origin", "https://outside.invalid")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void localOriginCanBeExplicitlyConfigured() throws Exception {
        mvc.perform(options("/api/v1/student/login")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
    }

    @Test
    void loginIsPublicWithoutJwt() throws Exception {
        for (String role : new String[]{"mentor", "student"}) {
            mvc.perform(post("/api/v1/" + role + "/login").header("Origin", FRONTEND))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Access-Control-Allow-Origin", FRONTEND));
        }
    }

    @Test
    void healthRoutesPublicButMetricsAndNormalApisProtected() throws Exception {
        for (String endpoint : new String[]{"/livez", "/readyz", "/actuator/health"}) {
            mvc.perform(get(endpoint)).andExpect(status().isOk());
        }
        mvc.perform(get("/actuator/prometheus")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/private")).andExpect(status().isUnauthorized());
    }

    @Test
    void exactOriginValidationRejectsWildcardsAndPaths() {
        CorsConfig config = new CorsConfig();
        for (String invalid : new String[]{"*", "https://*.vercel.app", "https://example.com/path",
                "http://untrusted.invalid", "https://user@example.com"}) {
            assertThrows(IllegalArgumentException.class, () -> config.corsConfigurationSource(invalid));
        }
    }

    @Configuration
    @EnableWebMvc
    @Import({CorsConfig.class, CommonSecurityConfig.class, TestEndpoints.class})
    static class TestWebConfig {

        @Bean
        JwtDecoder jwtDecoder() {
            return token -> { throw new JwtException("No JWT decoder in route test"); };
        }

        @Bean
        JwtAuthenticationConverter converter() {
            return new JwtAuthenticationConverter();
        }
    }

    // Stub endpoints test the actual security filter chain without touching a database or credentials.
    @RestController
    static class TestEndpoints {
        @PostMapping({"/api/v1/mentor/login", "/api/v1/student/login"})
        String login() { return "ok"; }

        @GetMapping({"/livez", "/readyz", "/actuator/health", "/actuator/prometheus", "/api/v1/private"})
        String status() { return "ok"; }
    }
}
