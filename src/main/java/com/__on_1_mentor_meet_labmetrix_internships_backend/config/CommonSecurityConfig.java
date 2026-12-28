package com.__on_1_mentor_meet_labmetrix_internships_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class CommonSecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public SecurityFilterChain apiSecurity(
            HttpSecurity http,
            JwtDecoder decoder,
            JwtAuthenticationConverter converter,
            @org.springframework.beans.factory.annotation.Qualifier("corsConfigurationSource") CorsConfigurationSource corsConfigurationSource
    ) throws Exception {

        return http

                .csrf(csrf -> csrf.disable())
                .requestCache(cache -> cache.disable())

                .cors(cors -> cors.configurationSource(
                        corsConfigurationSource
                		))

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // CORS preflight requests
                		.requestMatchers(
                		        HttpMethod.OPTIONS, "/**"
                		).permitAll()

                		.requestMatchers(
                		        HttpMethod.GET,
                		        "/api/v1/mentor/username/availability",
                		        "/api/v1/student/username/availability"
                		).permitAll()

                        // Public health status only; metrics and other management endpoints still require authentication.
                        .requestMatchers(HttpMethod.GET,
                                "/livez", "/readyz", "/actuator/health",
                                "/actuator/health/liveness", "/actuator/health/readiness").permitAll()
                        .requestMatchers(HttpMethod.HEAD,
                                "/livez", "/readyz", "/actuator/health",
                                "/actuator/health/liveness", "/actuator/health/readiness").permitAll()

                        // Registration and login
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/mentor/register",
                                "/api/v1/mentor/login",
                                "/api/v1/student/register",
                                "/api/v1/student/login"
                        ).permitAll()

                        // Password recovery
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/mentor/forgot-password",
                                "/api/v1/mentor/reset-password",
                                "/api/v1/student/forgot-password",
                                "/api/v1/student/reset-password"
                        ).permitAll()

                        // Refresh/revoke authenticate the existing opaque refresh token in the request body.
                        .requestMatchers(HttpMethod.POST,
                                "/api/v1/auth/tokens/refresh",
                                "/api/v1/auth/tokens/revoke").permitAll()

                        // Remaining endpoints require JWT
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt -> jwt
                                .decoder(decoder)
                                .jwtAuthenticationConverter(converter)
                        )
                )

                .build();
    }
}