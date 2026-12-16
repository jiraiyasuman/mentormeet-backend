package com.__on_1_mentor_meet_labmetrix_internships_backend.config.security;

import java.util.Base64;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.server.resource.authentication.*;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

@Configuration
public class JwtConfig {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.issuer}")
    private String issuer;

    @Value("${app.jwt.audience}")
    private String audience;

    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private static final int MINIMUM_KEY_LENGTH = 32;

    // =====================================================
    // JWT SECRET KEY
    // =====================================================

    @Bean
    public SecretKey jwtSecretKey() {

        if (secret == null || secret.isBlank()) {

            throw new IllegalStateException(
                "JWT_SECRET must not be null or empty"
            );
        }

        byte[] decodedKey;

        try {

            decodedKey = Base64.getDecoder()
                    .decode(secret.trim());

        } catch (IllegalArgumentException ex) {

            throw new IllegalStateException(
                "JWT_SECRET must be a valid standard Base64 encoded string",
                ex
            );
        }

        if (decodedKey.length < MINIMUM_KEY_LENGTH) {

            throw new IllegalStateException(
                "JWT secret must contain at least 256 bits"
            );
        }

        return new SecretKeySpec(
                decodedKey,
                HMAC_ALGORITHM
        );
    }

    // =====================================================
    // JWT ENCODER
    // =====================================================

    @Bean
    public JwtEncoder jwtEncoder(SecretKey secretKey) {

        return new NimbusJwtEncoder(
                new ImmutableSecret<>(secretKey)
        );
    }

    // =====================================================
    // JWT DECODER
    // =====================================================

    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey secretKey,
            JwtBlacklistValidator blacklistValidator) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        OAuth2TokenValidator<Jwt> issuerValidator =
                JwtValidators.createDefaultWithIssuer(issuer);

        OAuth2TokenValidator<Jwt> audienceValidator = jwt -> {

            List<String> audiences = jwt.getAudience();

            if (audiences != null &&
                    audiences.contains(audience)) {

                return OAuth2TokenValidatorResult.success();
            }

            return OAuth2TokenValidatorResult.failure(
                new OAuth2Error(
                    "invalid_token",
                    "Invalid or missing JWT audience",
                    null
                )
            );
        };


        // Validate cryptographic claims before consulting Redis.
        decoder.setJwtValidator(jwt -> {
            var claims = new DelegatingOAuth2TokenValidator<>(issuerValidator, audienceValidator).validate(jwt);
            return claims.hasErrors() ? claims : blacklistValidator.validate(jwt);
        });

        return decoder;
    }

    // =====================================================
    // ROLE BASED ACCESS CONTROL
    // =====================================================

    @Bean
    public JwtAuthenticationConverter roleConverter() {

        JwtGrantedAuthoritiesConverter converter =
                new JwtGrantedAuthoritiesConverter();

        converter.setAuthoritiesClaimName("role");

        converter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter jwtConverter =
                new JwtAuthenticationConverter();

        jwtConverter.setJwtGrantedAuthoritiesConverter(
                converter
        );

        return jwtConverter;
    }
}