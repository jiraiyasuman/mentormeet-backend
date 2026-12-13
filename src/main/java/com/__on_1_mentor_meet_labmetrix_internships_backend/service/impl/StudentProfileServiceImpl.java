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
import org.springframework.security.oauth2.jwt.Jwt;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ServiceViews.*;
@Service
@Slf4j
public class StudentProfileServiceImpl implements StudentProfileService {
    private final StudentUserRepository repo;
    private final RedisSWRCache cache;
    @Autowired
    public StudentProfileServiceImpl(StudentUserRepository repo, RedisSWRCache cache) {
		super();
		this.repo = repo;
		this.cache = cache;
	}
    private Logger log = LoggerFactory.getLogger(StudentProfileServiceImpl.class);
	public Profile getPublicProfile(UUID id) {
        try {
            return cache.get("student:profile:"+id,Profile.class,()-> {
                log.debug("Student profile cache loader invoked");
                return repo.findById(id).filter(x->x.getStatus()==UserStatus.ACTIVE).map(x->new Profile(x.getId(),x.getUsername(),x.getFullName(),x.getSpecialization())).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
            });
        }
        catch(ResponseStatusException ex) {
            if(ex.getStatusCode().value()>=500) {
                log.error("getPublicProfile failed | status={}",ex.getStatusCode().value());
            }
            else {
                log.debug("getPublicProfile rejected | status={}",ex.getStatusCode().value());
            }
            throw ex;
        }
        catch(RuntimeException ex) {
            log.error("getPublicProfile failed | exceptionType={}",ex.getClass().getSimpleName());
            throw ex;
        }
    }
}
