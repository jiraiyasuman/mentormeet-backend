package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;

import java.time.Instant;
import java.util.UUID;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.MentorSession;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;

public record FeedbackEligibleSessionDto(
        UUID sessionId, String counterpartName, Instant startTime,
        Instant endedAt, String status) {

    public static FeedbackEligibleSessionDto from(MentorSession session, Role role) {
        String name = role == Role.MENTOR
                ? session.getStudent().getFullName()
                : session.getMentor().getFullName();
        return new FeedbackEligibleSessionDto(
                session.getId(), name, session.getScheduledStart(),
                session.getEndedAt(), session.getStatus().name());
    }
}
