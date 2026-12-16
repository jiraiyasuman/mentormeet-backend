package com.__on_1_mentor_meet_labmetrix_internships_backend.config.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class JwtBlacklistValidator
        implements OAuth2TokenValidator<Jwt> {

    private static final Logger log =
            LoggerFactory.getLogger(JwtBlacklistValidator.class);

    private final TokenBlacklistService blacklistService;

    public JwtBlacklistValidator(
            TokenBlacklistService blacklistService) {

        this.blacklistService = blacklistService;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {

        if (jwt == null) {
            return failure("JWT must not be null");
        }

        String jti = jwt.getId();

        if (jti == null ||
                jti.isBlank() ||
                jwt.getExpiresAt() == null) {

            log.warn("JWT rejected: required claims missing");

            return failure("Required JWT claims are missing");
        }

        try {

            boolean blacklisted =
                    blacklistService.isBlacklisted(jti);

            if (blacklisted) {

                log.warn("Revoked JWT rejected");

                return failure("JWT token has been revoked");
            }

            // Never log the raw JWT or its claims.

            return OAuth2TokenValidatorResult.success();

        } catch (RuntimeException ex) {

            log.error(
                    "JWT blacklist validation failed: "
                    + "Unable to verify token revocation status",
                    ex
            );

            return failure("Token validation unavailable");
        }
    }

    private OAuth2TokenValidatorResult failure(String message) {

        return OAuth2TokenValidatorResult.failure(
                new OAuth2Error(
                        "invalid_token",
                        message,
                        null
                )
        );
    }
}