package com.__on_1_mentor_meet_labmetrix_internships_backend.service.impl;
import java.util.*;
import java.time.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.security.oauth2.jwt.Jwt;


import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.*;

import jakarta.persistence.EntityManager;

import com.__on_1_mentor_meet_labmetrix_internships_backend.config.security.JwtService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ServiceViews.*;
@Service
public class RefreshTokenServiceImpl implements RefreshTokenService, LoginTokenIssuer {
    private final com.__on_1_mentor_meet_labmetrix_internships_backend.config.security.TokenBlacklistService blacklist;
    private final long refreshExpiration;
    private final RefreshTokenRepository repo;
    private final MentorUserRepository mentors;
    private final StudentUserRepository students;
    private final SessionGuard guard;
    private final JwtService jwtService;
    private final JdbcTemplate jdbc;
    private final EntityManager em;
    private Logger log = LoggerFactory.getLogger(RefreshTokenServiceImpl.class);
    @Autowired
    public RefreshTokenServiceImpl(RefreshTokenRepository repo, MentorUserRepository mentors,
			StudentUserRepository students, SessionGuard guard, JwtService jwtService, JdbcTemplate jdbc,
			EntityManager em, com.__on_1_mentor_meet_labmetrix_internships_backend.config.security.TokenBlacklistService blacklist,
            @org.springframework.beans.factory.annotation.Value("${app.refresh-token.expiration}") long refreshExpiration) {
		super();
		this.repo = repo;
		this.mentors = mentors;
		this.students = students;
		this.guard = guard;
		this.jwtService = jwtService;
		this.jdbc = jdbc;
		this.em = em;
        this.blacklist = blacklist;
        if (refreshExpiration <= 0) throw new IllegalArgumentException("Invalid refresh expiration");
        this.refreshExpiration = refreshExpiration;
	}
	private String hash(String raw) {
        try {
            return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        }
        catch(java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
    private String random() {
        byte[] b=new byte[32];
        new java.security.SecureRandom().nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }
    private void lock(UUID family) {
        jdbc.query("select pg_advisory_xact_lock(?)",rs-> {
        },family.getMostSignificantBits());
    }
    private RefreshToken lookup(String raw) {
        if(raw==null||raw.length()!=43)throw invalid();
        return repo.findByTokenHash(hash(raw)).orElseThrow(this::invalid);
    }
    private static final class RefreshReuseException extends ResponseStatusException {
        RefreshReuseException() { super(HttpStatus.UNAUTHORIZED, "Invalid refresh token"); }
    }
    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid refresh token");
    }
    private Tokens mint(RefreshToken r,String raw) {
        String access;
        if(r.getOwnerRole()==Role.MENTOR) {
            if(r.getMentor().getStatus()!=UserStatus.ACTIVE)throw invalid();
            access=jwtService.generateMentorToken(r.getMentor());
        }
        else {
            if(r.getStudent().getStatus()!=UserStatus.ACTIVE)throw invalid();
            access=jwtService.generateStudentToken(r.getStudent());
        }
        return new Tokens(access,raw);
    }
    @Transactional 
    public Tokens issue(Jwt jwt) {
        try {
            guard.account(jwt);
            return issueForAuthenticatedUser(guard.id(jwt), guard.role(jwt));
        } catch (RuntimeException ex) {
            throw ex;
        }
    }

    @Override
    @Transactional
    public Tokens issueForAuthenticatedUser(UUID userId, Role role) {
        try {
            blacklist.requireAvailable();
            var r = new RefreshToken();
            if (role == Role.MENTOR) r.setMentor(mentors.findById(userId).orElseThrow(this::invalid));
            else if (role == Role.STUDENT) r.setStudent(students.findById(userId).orElseThrow(this::invalid));
            else throw invalid();
            r.setFamilyId(UUID.randomUUID());
            String raw=random();
            r.setTokenHash(hash(raw));
            r.setExpiresAt(Instant.now().plusSeconds(refreshExpiration));
            initializeAudit(r);
            Tokens result = mint(r, raw);
            repo.saveAndFlush(r);
            log.debug("Refresh token family created");
            return result;
        }
        catch(ResponseStatusException ex) {
            if(ex.getStatusCode().value()>=500) {
                log.error("issue failed | status={}",ex.getStatusCode().value());
            }
            else {
                log.debug("issue rejected | status={}",ex.getStatusCode().value());
            }
            throw ex;
        }
        catch(RuntimeException ex) {
            log.error("issue failed | exceptionType={}",ex.getClass().getSimpleName());
            throw ex;
        }
    }
    @Transactional(noRollbackFor=RefreshReuseException.class) 
    public Tokens rotate(String raw) {
        try {
            var first=lookup(raw);
            UUID family=first.getFamilyId();
            lock(family);
            em.clear();
            var r=repo.findByTokenHashForUpdate(hash(raw)).orElseThrow(this::invalid);
            if(r.isUsed()||r.isRevoked()) {
                repo.revokeTokenFamily(family,Instant.now());
                log.warn("Refresh token reuse detected; family revocation requested");
                throw new RefreshReuseException();
            }
            if(r.isExpired())throw invalid();
            blacklist.requireAvailable();
            var next=new RefreshToken();
            next.setMentor(r.getMentor());
            next.setStudent(r.getStudent());
            next.setFamilyId(family);
            next.setExpiresAt(r.getExpiresAt());
            String token=random();
            next.setTokenHash(hash(token));
            Tokens result=mint(next,token);
            initializeAudit(next);
            repo.saveAndFlush(next);
            r.setUsedAt(Instant.now());
            r.setRevokedAt(Instant.now());
            r.setReplacedById(next.getId());
            repo.saveAndFlush(r);
            log.debug("Refresh token rotation staged");
            return result;
        }
        catch(ResponseStatusException ex) {
            if(ex.getStatusCode().value()>=500) {
                log.error("rotate failed | status={}",ex.getStatusCode().value());
            }
            else {
                log.debug("rotate rejected | status={}",ex.getStatusCode().value());
            }
            throw ex;
        }
        catch(RuntimeException ex) {
            log.error("rotate failed | exceptionType={}",ex.getClass().getSimpleName());
            throw ex;
        }
    }
    @Transactional 
    public void revoke(String raw) {
        try {
            var r=lookup(raw);
            lock(r.getFamilyId());
            repo.revokeTokenFamily(r.getFamilyId(),Instant.now());
            log.info("Refresh token family revocation staged");
        }
        catch(ResponseStatusException ex) {
            if(ex.getStatusCode().value()>=500) {
                log.error("revoke failed | status={}",ex.getStatusCode().value());
            }
            else {
                log.debug("revoke rejected | status={}",ex.getStatusCode().value());
            }
            throw ex;
        }
        catch(RuntimeException ex) {
            log.error("revoke failed | exceptionType={}",ex.getClass().getSimpleName());
            throw ex;
        }
    }
    private void initializeAudit(RefreshToken token) {

        Instant now = Instant.now();

        String actor;

        if (token.getMentor() != null) {
            actor = "MENTOR:" + token.getMentor().getId();
        } else if (token.getStudent() != null) {
            actor = "STUDENT:" + token.getStudent().getId();
        } else {
            throw new IllegalStateException(
                "Refresh token must have an owner"
            );
        }

        token.setCreatedAt(now);
        token.setUpdatedAt(now);
        token.setCreatedBy(actor);
        token.setUpdatedBy(actor);
    }
}
