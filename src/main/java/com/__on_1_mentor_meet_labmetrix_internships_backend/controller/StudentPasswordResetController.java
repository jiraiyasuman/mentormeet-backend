package com.__on_1_mentor_meet_labmetrix_internships_backend.controller;

import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.StudentPasswordResetService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.util.CommonUtil;

@RestController
@RequestMapping("/api/v1/student")
public class StudentPasswordResetController {
    private final StudentPasswordResetService service;

    public StudentPasswordResetController(StudentPasswordResetService service) {
        this.service = service;
    }
    @PostMapping("/reset-password")
    public ResponseEntity<?> reset(@Valid @RequestBody ResetPasswordRequestDto body) {
        service.consume(body.getToken(), body.getNewPassword());
        return CommonUtil.createBuildResponseMessage("Password reset successfully", HttpStatus.OK);
    }
}
