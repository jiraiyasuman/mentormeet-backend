package com.__on_1_mentor_meet_labmetrix_internships_backend.service;

import java.util.List;
import java.util.UUID;
import org.springframework.security.oauth2.jwt.Jwt;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;

public interface SessionFeedbackService {

    SessionFeedbackResponseDto submit(SessionFeedbackRequestDto request, Jwt jwt);

    List<FeedbackEligibleSessionDto> eligibleSessions(int page, int size, Jwt jwt);

    List<SessionFeedbackResponseDto> sessionFeedback(UUID sessionId, Jwt jwt);
}
