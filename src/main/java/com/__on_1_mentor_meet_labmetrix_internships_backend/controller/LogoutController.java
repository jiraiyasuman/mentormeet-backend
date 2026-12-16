package com.__on_1_mentor_meet_labmetrix_internships_backend.controller;

import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.SessionGuard;
import com.__on_1_mentor_meet_labmetrix_internships_backend.util.CommonUtil;

@RestController
@RequestMapping("/api/v1")
public class LogoutController {
    private final SessionGuard service;
    private final com.__on_1_mentor_meet_labmetrix_internships_backend.config.security.TokenBlacklistService blacklist;

    public LogoutController(SessionGuard service, com.__on_1_mentor_meet_labmetrix_internships_backend.config.security.TokenBlacklistService blacklist) {
        this.service = service;
        this.blacklist = blacklist;
    }
    // Access token revocation is separate from refresh-family revocation.
    @PostMapping({"/auth/logout","/mentor/logout","/student/logout"})
    public ResponseEntity<?> logout(@AuthenticationPrincipal Jwt jwt) {
        service.account(jwt);
        blacklist.blacklistToken(jwt);
        return ResponseEntity.noContent().build();
    }
}
