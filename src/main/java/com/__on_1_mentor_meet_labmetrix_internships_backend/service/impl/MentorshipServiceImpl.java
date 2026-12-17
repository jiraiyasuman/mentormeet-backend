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
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ServiceViews.*;
@Service
public class MentorshipServiceImpl implements MentorshipService {
    private final MentorshipRepository repo;
    private final MentorUserRepository mentors;
    private final StudentUserRepository students;
    private final SessionGuard guard;
    @Autowired
    public MentorshipServiceImpl(MentorshipRepository repo, MentorUserRepository mentors,
			StudentUserRepository students, SessionGuard guard) {
		super();
		this.repo = repo;
		this.mentors = mentors;
		this.students = students;
		this.guard = guard;
	}
	private Logger log = LoggerFactory.getLogger(MentorshipServiceImpl.class);
    private Link view(Mentorship m) {
        return new Link(m.getId(),m.getStudent().getId(),m.getMentor().getId(),m.getStatus());
    }
    @Transactional 
    public Link request(UUID mentor,Jwt jwt) {
        try {
            guard.account(jwt);
            if(guard.role(jwt)!=Role.STUDENT)throw SessionGuard.denied();
            var s=students.findById(guard.id(jwt)).orElseThrow();
            var m=mentors.findById(mentor).filter(x->x.getStatus()==UserStatus.ACTIVE).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
            if(repo.existsByStudent_IdAndMentor_Id(s.getId(),mentor))throw new ResponseStatusException(HttpStatus.CONFLICT,"A mentorship request already exists. Refresh requests to see its status.");
            var link=new Mentorship();
            link.setStudent(s);
            link.setMentor(m);
            link.setStatus(MentorshipStatus.PENDING);
            // The existing BaseEntity declares non-null audit columns.
            Instant now=Instant.now();
            String actor=guard.id(jwt).toString();
            link.setCreatedAt(now);
            link.setUpdatedAt(now);
            link.setCreatedBy(actor);
            link.setUpdatedBy(actor);
            var saved=repo.saveAndFlush(link);
            log.info("Mentorship request staged | id={}",saved.getId());
            return view(saved);
        }
        catch(ResponseStatusException ex) {
            if(ex.getStatusCode().value()>=500) {
                log.error("request failed | status={}",ex.getStatusCode().value());
            }
            else {
                log.debug("request rejected | status={}",ex.getStatusCode().value());
            }
            throw ex;
        }
        catch(RuntimeException ex) {
            log.error("request failed | exceptionType={}",ex.getClass().getSimpleName());
            throw ex;
        }
    }
    @Transactional 
    public Link decide(UUID id,boolean accept,Jwt jwt) {
        try {
            guard.account(jwt);
            var m=repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
            if(guard.role(jwt)!=Role.MENTOR||!m.isParticipant(guard.id(jwt),guard.role(jwt)))throw SessionGuard.denied();
            if(m.getStatus()!=MentorshipStatus.PENDING)throw new ResponseStatusException(HttpStatus.CONFLICT,"This request has already been decided. Refresh requests.");
            m.setStatus(accept?MentorshipStatus.ACTIVE:MentorshipStatus.REJECTED);
            m.setUpdatedAt(Instant.now());
            m.setUpdatedBy(guard.id(jwt).toString());
            var saved=repo.saveAndFlush(m);
            log.info("Mentorship decision staged | id={} status={}",saved.getId(),saved.getStatus());
            return view(saved);
        }
        catch(ResponseStatusException ex) {
            if(ex.getStatusCode().value()>=500) {
                log.error("decide failed | status={}",ex.getStatusCode().value());
            }
            else {
                log.debug("decide rejected | status={}",ex.getStatusCode().value());
            }
            throw ex;
        }
        catch(RuntimeException ex) {
            log.error("decide failed | exceptionType={}",ex.getClass().getSimpleName());
            throw ex;
        }
    }
    @Transactional(readOnly=true) 
    public List<Link> mine(Jwt jwt) {
        try {
            guard.account(jwt);
            return (guard.role(jwt)==Role.MENTOR?repo.findByMentor_Id(guard.id(jwt)):repo.findByStudent_Id(guard.id(jwt))).stream().map(this::view).toList();
        }
        catch(ResponseStatusException ex) {
            if(ex.getStatusCode().value()>=500) {
                log.error("mine failed | status={}",ex.getStatusCode().value());
            }
            else {
                log.debug("mine rejected | status={}",ex.getStatusCode().value());
            }
            throw ex;
        }
        catch(RuntimeException ex) {
            log.error("mine failed | exceptionType={}",ex.getClass().getSimpleName());
            throw ex;
        }
    }
}
