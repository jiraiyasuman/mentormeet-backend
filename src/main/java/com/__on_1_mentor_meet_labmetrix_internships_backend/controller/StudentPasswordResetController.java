package com.__on_1_mentor_meet_labmetrix_internships_backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ForgotPasswordRequestDto;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ResetPasswordRequestDto;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.PasswordRecoveryService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.StudentPasswordResetService;

@RestController
@RequestMapping("/api/v1/student")
public class StudentPasswordResetController {

    private final StudentPasswordResetService service;

    private final PasswordRecoveryService recovery;

    public StudentPasswordResetController(
            StudentPasswordResetService service,
            PasswordRecoveryService recovery) {

        this.service = service;
        this.recovery = recovery;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgot(
            @Valid @RequestBody ForgotPasswordRequestDto body,
            HttpServletRequest request) {

        recovery.request(
                Role.STUDENT,
                body.email(),
                request.getRemoteAddr()
        );

        return ResponseEntity.accepted()
                .cacheControl(CacheControl.noStore())
                .body(Map.of(
                        "status", "success",
                        "message",
                        "If an eligible account exists, "
                        + "a password reset link will be sent."
                ));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> reset(
            @Valid @RequestBody ResetPasswordRequestDto body,
            HttpServletRequest request) {

        recovery.checkResetAttempt(
                request.getRemoteAddr()
        );

        service.consume(
                body.getToken(),
                body.getNewPassword()
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(Map.of(
                        "status", "success",
                        "message", "Password reset successfully."
                ));
    }
}