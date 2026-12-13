package com.__on_1_mentor_meet_labmetrix_internships_backend.controller;

import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.MessageService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.util.CommonUtil;

@RestController
@RequestMapping("/api/v1/sessions/{sessionId}/messages")
public class MessageController {
    private final MessageService service;

    public MessageController(MessageService service) {
        this.service = service;
    }
    @PostMapping
    public ResponseEntity<?> send(@PathVariable("sessionId") UUID session, @Valid @RequestBody MessageRequestDto body, @AuthenticationPrincipal Jwt jwt) {
        if (!session.equals(body.getSessionId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Session ID mismatch");
        }
        return CommonUtil.createBuildResponse(service.send(session, body.getClientMsgId(), body.getType(), body.getLanguage(), body.getContent(), jwt), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<?> history(@PathVariable("sessionId") UUID session,
            @RequestParam(name="before", defaultValue="9223372036854775807") long before,
            @RequestParam(name="limit", defaultValue="50") int limit,
            @AuthenticationPrincipal Jwt jwt) {
        if (before <= 0 || limit < 1 || limit > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination");
        }
        return CommonUtil.createBuildResponse(service.history(session, before, limit, jwt), HttpStatus.OK);
    }
}
