package com.__on_1_mentor_meet_labmetrix_internships_backend.service.impl;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.SessionFeedbackRepository;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.SessionFeedbackService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.SessionGuard;

@Service
@Transactional
public class SessionFeedbackServiceImpl implements SessionFeedbackService {

    private final SessionFeedbackRepository feedbackRepository;
    private final SessionGuard guard;

    public SessionFeedbackServiceImpl(SessionFeedbackRepository feedbackRepository,
                                      SessionGuard guard) {
        this.feedbackRepository = feedbackRepository;
        this.guard = guard;
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    private void requireEnded(MentorSession session) {
        if (session.getStatus() != SessionStatus.ENDED) {
            throw conflict("Feedback is available only after the session ends.");
        }
    }

    private void validateRequest(SessionFeedbackRequestDto request) {
        if (request == null || request.sessionId() == null
                || request.rating() == null || request.rating() < 1
                || request.rating() > 5 || request.comments() == null
                || request.comments().isBlank() || request.comments().length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Select a completed session, rate it 1 to 5, and enter comments (maximum 1000 characters).");
        }
    }

    @Override
    public SessionFeedbackResponseDto submit(SessionFeedbackRequestDto request, Jwt jwt) {
        validateRequest(request);

        // Existing guard verifies the account, participation and active mentorship.
        // A pessimistic session lock serializes writes by both participants.
        MentorSession session = guard.check(request.sessionId(), jwt, false, true);
        requireEnded(session);
        Role role = guard.role(jwt);

        if (feedbackRepository.existsBySession_IdAndAuthorRole(session.getId(), role)) {
            throw conflict("You have already submitted feedback for this session.");
        }

        SessionFeedback feedback = new SessionFeedback(
                session, role, request.rating(), request.comments().strip());

        try {
            return SessionFeedbackResponseDto.from(feedbackRepository.saveAndFlush(feedback));
        } catch (DataIntegrityViolationException exception) {
            // PostgreSQL unique violation: database remains the last line of defense.
            for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
                if (cause instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
                    throw conflict("You have already submitted feedback for this session.");
                }
            }
            throw exception;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeedbackEligibleSessionDto> eligibleSessions(
            int page,
            int size,
            Jwt jwt) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid feedback page or size."
            );
        }

        guard.account(jwt);

        Role role = guard.role(jwt);

        return feedbackRepository.findEligibleSessions(
            guard.id(jwt),
            role == Role.MENTOR,
            role,
            SessionStatus.ENDED,
            MentorshipStatus.ACTIVE,
            PageRequest.of(page, size)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionFeedbackResponseDto> sessionFeedback(UUID sessionId, Jwt jwt) {
        MentorSession session = guard.check(sessionId, jwt, false, false);
        requireEnded(session);

        // Both session participants can read the feedback for this session only.
        return feedbackRepository.findAllBySession_IdOrderByCreatedAtAsc(session.getId())
                .stream().map(SessionFeedbackResponseDto::from).toList();
    }
}
