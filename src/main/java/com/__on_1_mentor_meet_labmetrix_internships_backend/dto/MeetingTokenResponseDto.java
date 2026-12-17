package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;

import java.time.Instant;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.UUID;

// The browser uses these exact JSON names. No secret is ever returned.
public record MeetingTokenResponseDto(long appId, String token, String roomId,
        String userId, String userName, UUID sessionId,
        @JsonFormat(shape = JsonFormat.Shape.STRING) Instant expiresAt,
        @JsonFormat(shape = JsonFormat.Shape.STRING) Instant endsAt) {
    @Override
    public String toString() {
        return "MeetingTokenResponseDto[redacted]";
    }
}
