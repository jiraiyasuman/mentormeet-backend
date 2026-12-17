package com.__on_1_mentor_meet_labmetrix_internships_backend.service;

import java.time.Duration;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;

@Component
public class PasswordRecoveryRateLimiter {
    private static final Logger log = LoggerFactory.getLogger(PasswordRecoveryRateLimiter.class);
    private static final DefaultRedisScript<Long> COUNTER = new DefaultRedisScript<>(
            "local n=redis.call('INCR',KEYS[1]); "
            + "if n==1 then redis.call('EXPIRE',KEYS[1],ARGV[1]); end; return n;", Long.class);
    private final StringRedisTemplate redis;

    public PasswordRecoveryRateLimiter(StringRedisTemplate redis) { this.redis = redis; }

    public void checkIp(String remoteAddress, boolean consuming) {
        String key = "password-reset:" + (consuming ? "consume:" : "request:")
                + PasswordRecoveryTokens.hash(remoteAddress == null ? "unknown" : remoteAddress);
        Long count;
        try {
            count = redis.execute(COUNTER, List.of(key), "60");
        } catch (RuntimeException e) {
            log.warn("Password recovery rate limiter unavailable; type={}", e.getClass().getSimpleName());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Password recovery temporarily unavailable.");
        }
        if (count == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        if (count > (consuming ? 20 : 10)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many requests. Please wait one minute.");
        }
    }

    // Same throttle for registered and unknown email addresses. No account lookup here.
    public boolean claimEmail(Role role, String normalizedEmail) {
        String key = "password-reset:cooldown:" + role.name() + ":" + PasswordRecoveryTokens.hash(normalizedEmail);
        try {
            return Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(key, "1", Duration.ofSeconds(60)));
        } catch (RuntimeException e) {
            log.warn("Password recovery cooldown unavailable; type={}", e.getClass().getSimpleName());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Password recovery temporarily unavailable.");
        }
    }
}
