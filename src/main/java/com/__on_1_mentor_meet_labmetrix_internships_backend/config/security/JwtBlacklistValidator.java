package com.__on_1_mentor_meet_labmetrix_internships_backend.config.security;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

// Import TokenBlacklistService from your service package.

@Component
public class JwtBlacklistValidator
        implements OAuth2TokenValidator<Jwt> {

    private final TokenBlacklistService blacklistService;
    
    

    @Autowired
    public JwtBlacklistValidator(TokenBlacklistService blacklistService) {
		super();
		this.blacklistService = blacklistService;
	}



	@Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {

        if (jwt.getId() == null ||
            jwt.getExpiresAt() == null) {

            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(
                            "invalid_token",
                            "Required JWT claims are missing",
                            null
                    )
            );
        }

        try {

            if (blacklistService.isBlacklisted(jwt.getId())) {

                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error(
                                "invalid_token",
                                "JWT token has been revoked",
                                null
                        )
                );
            }

            return OAuth2TokenValidatorResult.success();

        } catch (RuntimeException ex) {

            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(
                            "invalid_token",
                            "Token validation unavailable",
                            null
                    )
            );
        }
    }
}