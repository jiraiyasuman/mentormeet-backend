package com.__on_1_mentor_meet_labmetrix_internships_backend.controller;

import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.MentorSessionService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.util.CommonUtil;

@RestController
@RequestMapping("/api/v1/sessions")
public class MentorSessionController {
    private final MentorSessionService service;

    public MentorSessionController(MentorSessionService service) {
        this.service = service;
    }
    @PostMapping
    public ResponseEntity<?> call(@Valid @RequestBody InitiateCallRequestDto body, @AuthenticationPrincipal Jwt jwt) {
        return CommonUtil.createBuildResponse(service.call(body.mentorId(), body.minutes(), jwt), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}/answer")
    public ResponseEntity<?> answer(@PathVariable("id") UUID id, @Valid @RequestBody CallAnswerRequestDto body, @AuthenticationPrincipal Jwt jwt) {
        return CommonUtil.createBuildResponse(service.answer(id, body.accept(), jwt), HttpStatus.OK);
    }

    @PostMapping("/{id}/end")
    public ResponseEntity<?> end(@PathVariable("id") UUID id, @AuthenticationPrincipal Jwt jwt) {
        return CommonUtil.createBuildResponse(service.end(id, jwt), HttpStatus.OK);
    }
}
