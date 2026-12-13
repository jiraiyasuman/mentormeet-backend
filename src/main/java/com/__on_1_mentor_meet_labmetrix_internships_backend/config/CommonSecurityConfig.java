package com.__on_1_mentor_meet_labmetrix_internships_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class CommonSecurityConfig {

    // ============================================
    // PASSWORD ENCODER
    // ============================================

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder(12);
    }

    // ============================================
    // DEVELOPMENT ACTUATOR SECURITY
    // ============================================

    @Bean
    @Order(1)
    @Profile("dev")
    public SecurityFilterChain actuatorSecurity(
            HttpSecurity http) throws Exception {

        return http

                .securityMatcher(
                    "/actuator",
                    "/actuator/**"
                )

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                    .sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS
                    )
                )

                .authorizeHttpRequests(auth -> auth

                    .requestMatchers(
                        HttpMethod.GET,
                        "/actuator",
                        "/actuator/**"
                    ).permitAll()

                    .anyRequest().denyAll()
                )

                .build();
    }

    // ============================================
    // PRODUCTION ACTUATOR SECURITY
    // ============================================

    @Bean
    @Order(1)
    @Profile("!dev")
    public SecurityFilterChain productionActuatorSecurity(
            HttpSecurity http,
            JwtDecoder decoder,
            JwtAuthenticationConverter converter)
            throws Exception {

        return http

                .securityMatcher(
                    "/actuator",
                    "/actuator/**"
                )

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                    .sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS
                    )
                )

                .authorizeHttpRequests(auth -> auth

                    .requestMatchers(
                        HttpMethod.GET,
                        "/actuator/health",
                        "/actuator/health/liveness",
                        "/actuator/health/readiness"
                    ).permitAll()

                    .requestMatchers(
                        HttpMethod.GET,
                        "/actuator",
                        "/actuator/**"
                    ).hasRole("ADMIN")

                    .anyRequest().denyAll()
                )

                .oauth2ResourceServer(oauth -> oauth
                    .jwt(jwt -> jwt
                        .decoder(decoder)
                        .jwtAuthenticationConverter(converter)
                    )
                )

                .build();
    }

    // ============================================
    // APPLICATION API SECURITY
    // ============================================

    @Bean
    @Order(2)
    public SecurityFilterChain apiSecurity(
            HttpSecurity http,
            JwtDecoder decoder,
            JwtAuthenticationConverter converter)
            throws Exception {

        return http

                .csrf(csrf -> csrf.disable())

                .cors(Customizer.withDefaults())

                .sessionManagement(session -> session
                    .sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS
                    )
                )

                .authorizeHttpRequests(auth -> auth

                    // Public authentication endpoints

                    .requestMatchers(
                        HttpMethod.POST,
                        "/api/v1/mentor/reset-password",
                        "/api/v1/student/reset-password",
                        "/api/v1/auth/tokens/refresh",
                        "/api/v1/auth/tokens/revoke"
                    ).permitAll()

                    // Public profile endpoints

                    .requestMatchers(
                        HttpMethod.GET,
                        "/api/v1/mentor/profiles/*",
                        "/api/v1/student/profiles/*"
                    ).permitAll()

                    // Student-specific endpoints

                    .requestMatchers(
                        HttpMethod.POST,
                        "/api/v1/mentorships",
                        "/api/v1/sessions"
                    ).hasRole("STUDENT")

                    // Mentor-specific endpoints

                    .requestMatchers(
                        HttpMethod.PATCH,
                        "/api/v1/mentorships/*/decision",
                        "/api/v1/sessions/*/answer"
                    ).hasRole("MENTOR")

                    // Shared authenticated endpoints

                    .requestMatchers(
                        "/api/v1/sessions/**",
                        "/api/v1/mentorships/**",
                        "/api/v1/executions/**",
                        "/api/v1/auth/tokens/issue",
                        "/api/v1/auth/logout"
                    ).hasAnyRole("MENTOR", "STUDENT")

                    .anyRequest().denyAll()
                )

                .oauth2ResourceServer(oauth -> oauth
                    .jwt(jwt -> jwt
                        .decoder(decoder)
                        .jwtAuthenticationConverter(converter)
                    )
                )

                .build();
    }
}