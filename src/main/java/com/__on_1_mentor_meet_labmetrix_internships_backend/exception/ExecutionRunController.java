package com.__on_1_mentor_meet_labmetrix_internships_backend.exception;

import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.ExecutionRunService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.util.CommonUtil;

@RestController
@RequestMapping("/api/v1/executions")
public class ExecutionRunController {
    private final ExecutionRunService service;

    public ExecutionRunController(ExecutionRunService service) {
        this.service = service;
    }
    @PostMapping("/sessions/{sessionId}")
    public ResponseEntity<?> queue(@PathVariable("sessionId") UUID session, @Valid @RequestBody ExecutionRequestDto body, @AuthenticationPrincipal Jwt jwt) {
        return CommonUtil.createBuildResponse(service.queue(session, body.language(), jwt), HttpStatus.ACCEPTED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable("id") UUID id, @AuthenticationPrincipal Jwt jwt) {
        return CommonUtil.createBuildResponse(service.get(id, jwt), HttpStatus.OK);
    }
}
