package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;

import java.time.Instant;
import java.util.UUID;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.SessionFeedback;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;

public record SessionFeedbackResponseDto(
        UUID id, UUID sessionId, Role authorRole, Role recipientRole,
        Integer rating, String comments, Instant createdAt) {

    public static SessionFeedbackResponseDto from(SessionFeedback feedback) {
        Role author = feedback.getAuthorRole();
        return new SessionFeedbackResponseDto(
                feedback.getId(), feedback.getSession().getId(), author,
                author == Role.MENTOR ? Role.STUDENT : Role.MENTOR,
                feedback.getRating(), feedback.getComments(), feedback.getCreatedAt());
    }
}
