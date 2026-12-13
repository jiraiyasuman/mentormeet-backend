package com.__on_1_mentor_meet_labmetrix_internships_backend.controller;

import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.CodeDocumentService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.util.CommonUtil;

@RestController
@RequestMapping("/api/v1/sessions/{sessionId}/code")
public class CodeDocumentController {
    private final CodeDocumentService service;

    public CodeDocumentController(CodeDocumentService service) {
        this.service = service;
    }
    @GetMapping
    public ResponseEntity<?> get(@PathVariable("sessionId") UUID session, @AuthenticationPrincipal Jwt jwt) {
        return CommonUtil.createBuildResponse(service.get(session, jwt), HttpStatus.OK);
    }

    @PutMapping
    public ResponseEntity<?> save(@PathVariable("sessionId") UUID session, @Valid @RequestBody CodeDocumentRequestDto body, @AuthenticationPrincipal Jwt jwt) {
        return CommonUtil.createBuildResponse(service.save(session, body.language(), body.snapshot(), body.expectedRevision(), jwt), HttpStatus.OK);
    }
}
