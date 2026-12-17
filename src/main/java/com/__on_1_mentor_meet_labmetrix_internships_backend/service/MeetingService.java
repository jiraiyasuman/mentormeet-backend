package com.__on_1_mentor_meet_labmetrix_internships_backend.service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.DashboardDtos.Meeting;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.MeetingTokenResponseDto;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.MentorSession;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.SessionStatus;

@Service
public class MeetingService {
    private static final Logger log = LoggerFactory.getLogger(MeetingService.class);
    private final SessionGuard guard;
    private final ZegoTokenGenerator generator;
    private final long appId;
    private final String secret;
    private final long maxTokenSeconds;

    public MeetingService(SessionGuard guard, ZegoTokenGenerator generator,
            @Value("${app.zego.app-id:${zego.app-id:${ZEGO_APP_ID:0}}}") long appId,
            @Value("${app.zego.server-secret:${zego.server-secret:${ZEGO_SERVER_SECRET:}}}") String secret,
            @Value("${app.zego.token-expiration-seconds:${zego.token-expiration-seconds:${ZEGO_TOKEN_EXPIRATION_SECONDS:7200}}}") long maxTokenSeconds) {
        this.guard = guard;
        this.generator = generator;
        this.appId = appId;
        this.secret = secret;
        this.maxTokenSeconds = maxTokenSeconds;
    }

    private MentorSession available(UUID sessionId, Jwt jwt) {
        // Checks authenticated role, active account, session membership and ACTIVE mentorship.
        MentorSession s = guard.check(sessionId, jwt, false, true);
        Instant now = Instant.now();
        if (now.isBefore(s.getScheduledStart())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Session has not started. Join at the scheduled start time.");
        }
        if (!now.isBefore(s.getScheduledEnd())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Session has expired. Book another session.");
        }
        if (!Set.of(SessionStatus.SCHEDULED, SessionStatus.ACTIVE).contains(s.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Session is not available for joining.");
        }
        return s;
    }

    @Transactional
    public MeetingTokenResponseDto token(Meeting request, Jwt jwt) {
        MentorSession s = available(request.sessionId(), jwt);
        Instant now = Instant.now();
        if (appId <= 0 || appId > 0xffffffffL || secret == null
                || secret.getBytes(StandardCharsets.UTF_8).length != 32 || maxTokenSeconds <= 0) {
            log.warn("ZEGO video configuration missing or invalid; check app ID, server secret and token duration.");
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Video provider not configured.");
        }
        Instant ends = s.getScheduledEnd();
        Instant expires = Instant.ofEpochSecond(Math.min(ends.getEpochSecond(),
                now.getEpochSecond() + Math.min(maxTokenSeconds, 7200)));
        if (!expires.isAfter(now)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Session is about to expire.");
        }
        Role role = guard.role(jwt);
        // The dashboard enters the SESSION ID, not the room ID. Both participants' room
        // is derived from the persisted session. IDs use the UIKit-supported character set.
        String room = "room_" + s.getRoomId().toString().replace("-", "");
        String user = role.name().toLowerCase(Locale.ROOT) + "_" + guard.id(jwt).toString().replace("-", "");
        String name = role == Role.MENTOR ? s.getMentor().getFullName() : s.getStudent().getFullName();
        if (name == null || name.isBlank()) name = role.name();
        // The SDK limits user names by byte length; use a safe fallback for unusually long names.
        if (name.getBytes(StandardCharsets.UTF_8).length > 256) name = role.name();
        try {
            String token = generator.generate(appId, secret, room, user, now, expires);
            return new MeetingTokenResponseDto(appId, token, room, user, name, s.getId(), expires, ends);
        } catch (RuntimeException exception) {
            log.warn("ZEGO token generation failed; type={}", exception.getClass().getSimpleName());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Video token could not be generated.");
        }
        // Do not mark a session ACTIVE merely because a token was requested.
    }

    @Transactional(readOnly = true)
    public Map<String, Object> state(UUID sessionId, Jwt jwt) {
        MentorSession s = guard.check(sessionId, jwt, false, false);
        return Map.of("id", s.getId(), "status", s.getStatus().name(), "endsAt", s.getScheduledEnd());
    }

    @Transactional
    public Map<String, Object> joined(UUID sessionId, Jwt jwt) {
        MentorSession s = available(sessionId, jwt);
        Instant now = Instant.now();
        // This is an authenticated client-reported SDK join, not a provider-signed event.
        if (s.getStatus() == SessionStatus.SCHEDULED) {
            s.setStatus(SessionStatus.ACTIVE);
            s.setStartedAt(now);
            s.setUpdatedAt(now);
            s.setUpdatedBy(guard.id(jwt).toString());
        }
        return Map.of("id", s.getId(), "status", s.getStatus().name());
    }
}
