package com.__on_1_mentor_meet_labmetrix_internships_backend.controller;

import java.util.UUID;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.SessionFeedbackRequestDto;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.SessionFeedbackService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.util.CommonUtil;

@RestController
@RequestMapping("/api/v1/feedback")
public class SessionFeedbackController {

    private final SessionFeedbackService service;

    public SessionFeedbackController(SessionFeedbackService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> submit(
            @Valid @RequestBody SessionFeedbackRequestDto request,
            @AuthenticationPrincipal Jwt jwt) {
        return CommonUtil.createBuildResponse(
                service.submit(request, jwt), "Feedback submitted.", HttpStatus.CREATED);
    }

    @GetMapping("/eligible-sessions")
    public ResponseEntity<?> eligibleSessions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size,
            @AuthenticationPrincipal Jwt jwt) {
        return CommonUtil.createBuildResponse(
                service.eligibleSessions(page, size, jwt), HttpStatus.OK);
    }

    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<?> sessionFeedback(
            @PathVariable UUID sessionId,
            @AuthenticationPrincipal Jwt jwt) {
        return CommonUtil.createBuildResponse(
                service.sessionFeedback(sessionId, jwt), HttpStatus.OK);
    }
}
