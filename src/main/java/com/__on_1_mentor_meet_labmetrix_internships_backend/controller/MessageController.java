package com.__on_1_mentor_meet_labmetrix_internships_backend.controller;

import java.util.UUID;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.MessageRequestDto;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.MessageService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.util.CommonUtil;

@RestController
@RequestMapping("/api/v1/sessions/{sessionId}/messages")
public class MessageController {
    private final MessageService service;
    public MessageController(MessageService service){this.service=service;}

    @PostMapping
    public ResponseEntity<?> send(@PathVariable("sessionId") UUID session,
            @Valid @RequestBody MessageRequestDto body,@AuthenticationPrincipal Jwt jwt) {
        if(!session.equals(body.getSessionId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Session ID mismatch.");
        return noStore(CommonUtil.createBuildResponse(
            service.send(session,body.getClientMsgId(),body.getType(),body.getLanguage(),body.getContent(),jwt),HttpStatus.OK));
    }
    @GetMapping
    public ResponseEntity<?> history(@PathVariable("sessionId") UUID session,
            @RequestParam(name="before",required=false) Long before,
            @RequestParam(name="after",required=false) Long after,
            @RequestParam(name="limit",defaultValue="50") int limit,@AuthenticationPrincipal Jwt jwt) {
        if((before!=null&&after!=null)||(before!=null&&before<=0)||(after!=null&&after<0)||limit<1||limit>100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid chat pagination.");
        var messages=after!=null?service.after(session,after,limit,jwt):
            service.history(session,before==null?Long.MAX_VALUE:before,limit,jwt);
        return noStore(CommonUtil.createBuildResponse(messages,HttpStatus.OK));
    }
    private static ResponseEntity<?> noStore(ResponseEntity<?> response) {
        return ResponseEntity.status(response.getStatusCode()).cacheControl(CacheControl.noStore()).body(response.getBody());
    }
}
