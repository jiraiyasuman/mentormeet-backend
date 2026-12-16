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

        if (jwt == null || jwt.getId() == null || jwt.getId().isBlank() || jwt.getExpiresAt() == null) {
            throw new IllegalArgumentException("Invalid JWT claims");
        }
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

    public void requireAvailable() {
        try {
            String pong = redisTemplate.execute((org.springframework.data.redis.core.RedisCallback<String>) connection -> connection.ping());
            if (!"PONG".equalsIgnoreCase(pong)) throw new IllegalStateException("Redis ping failed");
        } catch (RuntimeException ex) {
            org.slf4j.LoggerFactory.getLogger(TokenBlacklistService.class).error("Redis unavailable for token issuance", ex);
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE, "Authentication temporarily unavailable", ex);
        }
    }

    public boolean isBlacklisted(String jti) {

        if (jti == null || jti.isBlank()) return true;
        Boolean result = redisTemplate.hasKey(PREFIX + jti);
        if (result == null) throw new IllegalStateException("Indeterminate Redis blacklist result");
        return result;
    }
}