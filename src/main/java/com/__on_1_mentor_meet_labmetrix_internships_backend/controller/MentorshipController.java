package com.__on_1_mentor_meet_labmetrix_internships_backend.controller;

import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.MentorshipService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.util.CommonUtil;

@RestController
@RequestMapping("/api/v1/mentorships")
public class MentorshipController {
    private final MentorshipService service;

    public MentorshipController(MentorshipService service) {
        this.service = service;
    }
    @PostMapping
    public ResponseEntity<?> request(@Valid @RequestBody MentorshipRequestDto body, @AuthenticationPrincipal Jwt jwt) {
        return CommonUtil.createBuildResponse(service.request(body.mentorId(), jwt), HttpStatus.OK);
    }

    @PatchMapping("/{id}/decision")
    public ResponseEntity<?> decide(@PathVariable("id") UUID id, @Valid @RequestBody MentorshipDecisionDto body, @AuthenticationPrincipal Jwt jwt) {
        return CommonUtil.createBuildResponse(service.decide(id, body.accept(), jwt), HttpStatus.OK);
    }

    @GetMapping("/mine")
    public ResponseEntity<?> mine(@AuthenticationPrincipal Jwt jwt) {
        return CommonUtil.createBuildResponse(service.mine(jwt), HttpStatus.OK);
    }
}
