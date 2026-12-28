package com.__on_1_mentor_meet_labmetrix_internships_backend.config;

import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisReactiveAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import static org.junit.jupiter.api.Assertions.*;

class RailwayProbeTest {

    @Test
    void productionHealthProbesWorkOnApplicationPortWhileManagementIsSeparate() throws Exception {
        int managementPort;
        try (ServerSocket availablePort = new ServerSocket(0)) {
            managementPort = availablePort.getLocalPort();
        }

        // Start a small HTTP application using the project's real prod properties and
        // security chain, but do not contact Supabase, Redis, or Gmail.
        try (var context = new SpringApplicationBuilder(ProbeApplication.class)
                .web(WebApplicationType.SERVLET)
                .profiles("prod")
                .run("--server.port=0",
                        "--management.server.port=" + managementPort,
                        "--management.server.address=127.0.0.1",
                        "--logging.file.name=" + System.getProperty("java.io.tmpdir") + "/mentormeet-probe-test.log",
                        "--spring.main.banner-mode=off",
                        "--springdoc.api-docs.enabled=false",
                        "--springdoc.swagger-ui.enabled=false")) {

            int port = Integer.parseInt(context.getEnvironment().getRequiredProperty("local.server.port"));
            assertNotEquals(managementPort, port);

            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
            assertEquals(200, request(client, port, "/livez").statusCode());
            var initiallyReady = request(client, port, "/readyz");
            assertEquals(200, initiallyReady.statusCode());
            assertTrue(initiallyReady.body().contains("UP"));
            assertFalse(initiallyReady.body().contains("components"));

            context.getBean(AtomicBoolean.class).set(false);
            assertEquals(503, request(client, port, "/readyz").statusCode());
            assertEquals(200, request(client, port, "/livez").statusCode());
        }
    }

    private static HttpResponse<String> request(HttpClient client, int port, String path) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                        .timeout(Duration.ofSeconds(10)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Configuration
    @EnableAutoConfiguration(exclude = {
            DataSourceAutoConfiguration.class,
            HibernateJpaAutoConfiguration.class,
            FlywayAutoConfiguration.class,
            RedisAutoConfiguration.class,
            RedisReactiveAutoConfiguration.class,
            RedisRepositoriesAutoConfiguration.class
    })
    @Import({CorsConfig.class, CommonSecurityConfig.class})
    static class ProbeApplication {

        @Bean
        JwtDecoder jwtDecoder() {
            return token -> { throw new JwtException("No JWT decoder in health probe test"); };
        }

        @Bean
        JwtAuthenticationConverter converter() {
            return new JwtAuthenticationConverter();
        }

        @Bean
        AtomicBoolean redisHealthy() { return new AtomicBoolean(true); }

        @Bean
        HealthIndicator dbHealthIndicator() { return () -> Health.up().build(); }

        @Bean
        HealthIndicator redisHealthIndicator(AtomicBoolean redisHealthy) {
            return () -> redisHealthy.get() ? Health.up().build() : Health.down().build();
        }
    }
}
