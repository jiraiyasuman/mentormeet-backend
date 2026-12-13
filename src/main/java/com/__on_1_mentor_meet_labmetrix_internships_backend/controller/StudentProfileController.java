package com.__on_1_mentor_meet_labmetrix_internships_backend.controller;

import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.StudentProfileService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.util.CommonUtil;

@RestController
@RequestMapping("/api/v1/student")
public class StudentProfileController {
    private final StudentProfileService service;

    public StudentProfileController(StudentProfileService service) {
        this.service = service;
    }
    @GetMapping("/profiles/{id}")
    public ResponseEntity<?> profile(@PathVariable("id") UUID id) {
        return CommonUtil.createBuildResponse(service.getPublicProfile(id), HttpStatus.OK);
    }
}
