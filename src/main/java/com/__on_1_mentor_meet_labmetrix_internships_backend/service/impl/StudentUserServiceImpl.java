package com.__on_1_mentor_meet_labmetrix_internships_backend.service.impl;

import java.time.Instant;
import java.util.Locale;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.__on_1_mentor_meet_labmetrix_internships_backend.config.security.JwtService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.config.security.StudentUsernameBloomFilterService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ServiceViews.Profile;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.StudentUser;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.StudentUserRepository;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.*;

@Service

public class StudentUserServiceImpl implements StudentUserService {
    private final StudentUserRepository repo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtDecoder decoder;
    private final RefreshTokenService refreshTokens;
    private final StudentUsernameBloomFilterService bloom;

    @Autowired
    public StudentUserServiceImpl(StudentUserRepository repo, PasswordEncoder encoder,
    		@Qualifier("studentAuthenticationManager") AuthenticationManager authenticationManager,
            JwtService jwtService, JwtDecoder decoder, RefreshTokenService refreshTokens,
            StudentUsernameBloomFilterService bloom) {
        this.repo = repo;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.decoder = decoder;
        this.refreshTokens = refreshTokens;
        this.bloom = bloom;
    }

    private String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    @Transactional
    public Profile register(StudentRegistrationDto request) {
        String username = normalize(request.getUsername());
        String email = normalize(request.getEmail());
        if (repo.existsByUsername(username) || repo.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username or email already registered");
        }
        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password exceeds BCrypt byte limit");
        }
        StudentUser user = new StudentUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(request.getFullName().trim());
        user.setPasswordHash(encoder.encode(request.getPassword()));
        user.setStatus(UserStatus.ACTIVE);
        user.setInstitution(request.getInstitution());
        user.setCourse(request.getCourse());
        user.setSpecialization(request.getSpecialization());
        user.setLearningGoal(request.getLearningGoal());
        // BaseEntity audit fields are non-null even without JPA auditing enabled.
        Instant now = Instant.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        user.setCreatedBy("self-registration");
        user.setUpdatedBy("self-registration");
        try {
            user = repo.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            // PostgreSQL unique violation (including concurrent registrations).
            for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
                if (cause instanceof java.sql.SQLException sql && "23505".equals(sql.getSQLState())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Username or email already registered");
                }
            }
            throw ex;
        }
        org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(
            new org.springframework.transaction.support.TransactionSynchronization() {
                @Override public void afterCommit() { bloom.addUsername(username); }
            });
        return new Profile(user.getId(), user.getUsername(), user.getFullName(), user.getSpecialization());
    }

    @Override
    public LoginTokensDto login(UserLoginDto request) {
        // UserLoginDto accepts email; UserDetailsService expects username.
        StudentUser user = repo.findByEmail(normalize(request.getEmail())).orElse(null);
        try {
            // A dummy invalid username lets DaoAuthenticationProvider perform its
            // usual missing-user password timing mitigation.
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    user == null ? "!missing-user!" : user.getUsername(), request.getPassword()));
        } catch (AuthenticationException ex) {
            throw invalidCredentials();
        }
        if (user == null || user.getStatus() != UserStatus.ACTIVE) throw invalidCredentials();
        // Existing issue(Jwt) API requires a validated JWT. It mints the final pair.
        var identity = decoder.decode(jwtService.generateStudentToken(user));
        var tokens = refreshTokens.issue(identity);
        return new LoginTokensDto(tokens.accessToken(), tokens.refreshToken(), "Bearer");
    }

    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
    }

    @Override
    @Transactional(readOnly = true)
    public UsernameAvailabilityDto usernameAvailability(String username) {
        String normalized = normalize(username);
        if (!normalized.matches("[a-z0-9_]{4,30}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid username format");
        }
        boolean available = !repo.existsByUsername(normalized);
        return new UsernameAvailabilityDto(normalized, available,
                available ? "Username available" : "Username unavailable");
    }
}
