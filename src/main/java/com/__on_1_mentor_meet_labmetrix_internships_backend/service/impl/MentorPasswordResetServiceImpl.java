package com.__on_1_mentor_meet_labmetrix_internships_backend.service.impl;
import java.util.*;
import java.time.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
@Service
@Slf4j
public class MentorPasswordResetServiceImpl implements MentorPasswordResetService {
	private Logger log = LoggerFactory.getLogger(MentorPasswordResetServiceImpl.class);
	private final MentorTokenRepository repo;
    private final org.springframework.security.crypto.password.PasswordEncoder encoder;
    @Autowired
    public MentorPasswordResetServiceImpl( MentorTokenRepository repo, PasswordEncoder encoder) {
		super();
		
		this.repo = repo;
		this.encoder = encoder;
	}

	@Transactional 
	public void consume(String token,String newPassword) {
        try {
            if(token==null||token.length()>256||newPassword==null||newPassword.length()<12||newPassword.length()>72)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            var t=repo.findByTokenForUpdate(token).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid token"));
            if(!t.getExpiryDateTime().isAfter(LocalDateTime.now()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Expired token");
            var user=t.getMentorUser();
            user.setPasswordHash(encoder.encode(newPassword));
            repo.delete(t);
            log.info("Mentor password reset staged for commit");
        }
        catch(ResponseStatusException ex) {
            if(ex.getStatusCode().value()>=500) {
                log.error("consume failed | status={}",ex.getStatusCode().value());
            }
            else {
                log.debug("consume rejected | status={}",ex.getStatusCode().value());
            }
            throw ex;
        }
        catch(RuntimeException ex) {
            log.error("consume failed | exceptionType={}",ex.getClass().getSimpleName());
            throw ex;
        }
    }
}
