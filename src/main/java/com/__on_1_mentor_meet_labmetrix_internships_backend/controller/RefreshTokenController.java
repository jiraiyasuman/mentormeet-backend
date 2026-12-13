package com.__on_1_mentor_meet_labmetrix_internships_backend.controller;

import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.RefreshTokenService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.util.CommonUtil;

@RestController
@RequestMapping("/api/v1/auth")
public class RefreshTokenController {
    private final RefreshTokenService service;

    public RefreshTokenController(RefreshTokenService service) {
        this.service = service;
    }
    public record RefreshRequest(@jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(min=43,max=43) String refreshToken) {
        @Override public String toString() { return "RefreshRequest[REDACTED]"; }
    }

    private ResponseEntity<?> tokens(com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ServiceViews.Tokens tokens) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(java.util.Map.of(
            "accessToken", tokens.accessToken(), "refreshToken", tokens.refreshToken(), "tokenType", "Bearer"));
    }

    @PostMapping("/tokens/issue")
    public ResponseEntity<?> issue(@AuthenticationPrincipal Jwt jwt) {
        return tokens(service.issue(jwt));
    }

    @PostMapping("/tokens/refresh")
    public ResponseEntity<?> refresh(@Valid @RequestBody RefreshRequest body) {
        return tokens(service.rotate(body.refreshToken()));
    }

    @PostMapping("/tokens/revoke")
    public ResponseEntity<?> revoke(@Valid @RequestBody RefreshRequest body) {
        service.revoke(body.refreshToken());
        return ResponseEntity.noContent().build();
    }
}
