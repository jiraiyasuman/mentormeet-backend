package com.__on_1_mentor_meet_labmetrix_internships_backend.controller;

import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.MentorUserService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.util.CommonUtil;

@RestController
@RequestMapping("/api/v1/mentor")
public class MentorUserController {
    private final MentorUserService service;
    public MentorUserController(MentorUserService service) { this.service = service; }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody MentorRegistrationDto request) {
        return CommonUtil.createBuildResponse(service.register(request), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody UserLoginDto request) {
        var response = CommonUtil.createBuildResponse(service.login(request), HttpStatus.OK);
        HttpHeaders headers = new HttpHeaders();
        headers.putAll(response.getHeaders());
        headers.setCacheControl(CacheControl.noStore());
        return new ResponseEntity<>(response.getBody(), headers, response.getStatusCode());
    }

    @GetMapping("/username/availability")
    public ResponseEntity<?> availability(@RequestParam("username") String username) {
        return CommonUtil.createBuildResponse(service.usernameAvailability(username), HttpStatus.OK);
    }
}
