package com.__on_1_mentor_meet_labmetrix_internships_backend.controller;

import java.util.UUID;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.*;
import jakarta.validation.Valid;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.MeetingService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.DashboardDtos.Meeting;
import com.__on_1_mentor_meet_labmetrix_internships_backend.util.CommonUtil;

@RestController
@RequestMapping("/api/v1")
public class MeetingController {
    private final MeetingService service;
    public MeetingController(MeetingService service) { this.service = service; }

    // Canonical path plus compatibility with the older frontend URL.
    @PostMapping({"/meetings/token", "/zego/token"})
    public ResponseEntity<?> token(@Valid @RequestBody Meeting request, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(java.util.Map.of("status", "success", "data", service.token(request, jwt)));
    }

    @GetMapping("/meetings/{sessionId}/state")
    public ResponseEntity<?> state(@PathVariable("sessionId") UUID sessionId, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(java.util.Map.of("status", "success", "data", service.state(sessionId, jwt)));
    }

    @PostMapping("/meetings/{sessionId}/joined")
    public ResponseEntity<?> joined(@PathVariable("sessionId") UUID sessionId, @AuthenticationPrincipal Jwt jwt) {
        return CommonUtil.createBuildResponse(service.joined(sessionId, jwt), HttpStatus.OK);
    }
}
