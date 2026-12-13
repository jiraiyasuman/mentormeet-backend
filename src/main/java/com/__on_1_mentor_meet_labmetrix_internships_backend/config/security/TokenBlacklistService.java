package com.__on_1_mentor_meet_labmetrix_internships_backend.config.security;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service

public class TokenBlacklistService {

    private final StringRedisTemplate redisTemplate;

    private static final String PREFIX = "jwt:blacklist:";
    
    
    @Autowired
    public TokenBlacklistService(StringRedisTemplate redisTemplate) {
		super();
		this.redisTemplate = redisTemplate;
	}

	public void blacklistToken(Jwt jwt) {

        Duration remaining = Duration.between(
            Instant.now(),
            jwt.getExpiresAt()
        ).plusSeconds(60);

        if (!remaining.isNegative() && !remaining.isZero()) {

            redisTemplate.opsForValue().set(
                PREFIX + jwt.getId(),
                "REVOKED",
                remaining
            );
        }
    }

    public boolean isBlacklisted(String jti) {

        return Boolean.TRUE.equals(
            redisTemplate.hasKey(PREFIX + jti)
        );
    }
}