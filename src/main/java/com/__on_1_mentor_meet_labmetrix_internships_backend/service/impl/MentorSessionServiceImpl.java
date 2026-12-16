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
import org.springframework.data.redis.core.StringRedisTemplate;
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
public class MentorSessionServiceImpl implements MentorSessionService {
    private final MentorSessionRepository repo;
    private final MentorUserRepository mentors;
    private final StudentUserRepository students;
    private final MentorshipRepository links;
    private final SessionGuard guard;
    private final org.springframework.data.redis.core.StringRedisTemplate redis;
    @Autowired private org.springframework.jdbc.core.JdbcTemplate dashboardJdbc;
    @Autowired
    public MentorSessionServiceImpl(MentorSessionRepository repo, MentorUserRepository mentors,
			StudentUserRepository students, MentorshipRepository links, SessionGuard guard, StringRedisTemplate redis
			) {
		super();
		this.repo = repo;
		this.mentors = mentors;
		this.students = students;
		this.links = links;
		this.guard = guard;
		this.redis = redis;
	}
	private Logger log = LoggerFactory.getLogger(MentorSessionServiceImpl.class);
    private Session view(MentorSession s) {
        return new Session(s.getId(),s.getRoomId(),s.getStatus(),s.getScheduledStart(),s.getDurationMin());
    }
    @Transactional 
    public Session call(UUID mentor,int minutes,Jwt jwt) {
        try {
            guard.account(jwt);
            if(guard.role(jwt)!=Role.STUDENT)throw SessionGuard.denied();
            if(minutes<1||minutes>120)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            UUID student=guard.id(jwt);
            dashboardJdbc.queryForObject("select id from mentor_user where id=? for update",UUID.class,mentor);
            dashboardJdbc.queryForObject("select id from student_user where id=? for update",UUID.class,student);
            Instant now=Instant.now();
            if(dashboardJdbc.queryForObject("select count(*) from sessions where (mentor_id=? or student_id=?) and status in ('SCHEDULED','RINGING','ACTIVE') and scheduled_start<? and scheduled_start+duration_min*interval '1 minute'>?",Long.class,mentor,student,java.sql.Timestamp.from(now.plusSeconds(minutes*60L)),java.sql.Timestamp.from(now))>0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Overlapping session");
            if(!links.existsByStudent_IdAndMentor_IdAndStatus(student,mentor,MentorshipStatus.ACTIVE))throw SessionGuard.denied();
            if(!Boolean.TRUE.equals(redis.hasKey("presence:MENTOR:"+mentor)))throw new ResponseStatusException(HttpStatus.CONFLICT,"Mentor offline");
            var busy=List.of(SessionStatus.RINGING,SessionStatus.ACTIVE);
            if(repo.existsByMentor_IdAndStatusIn(mentor,busy)||repo.existsByStudent_IdAndStatusIn(student,busy))throw new ResponseStatusException(HttpStatus.CONFLICT,"Busy");
            var s=new MentorSession();
            s.setMentor(mentors.findById(mentor).filter(x->x.getStatus()==UserStatus.ACTIVE).orElseThrow());
            s.setStudent(students.findById(student).orElseThrow());
            s.setInitiatedBy(Role.STUDENT);
            s.setScheduledStart(Instant.now());
            s.setDurationMin(minutes);
            s.setRingingDeadline(Instant.now().plusSeconds(30));
            s.setStatus(SessionStatus.RINGING);
            var saved=repo.saveAndFlush(s);
            log.info("Session transition staged | sessionId={} status={}",saved.getId(),saved.getStatus());
            return view(saved);
        }
        catch(ResponseStatusException ex) {
            if(ex.getStatusCode().value()>=500) {
                log.error("call failed | status={}",ex.getStatusCode().value());
            }
            else {
                log.debug("call rejected | status={}",ex.getStatusCode().value());
            }
            throw ex;
        }
        catch(RuntimeException ex) {
            log.error("call failed | exceptionType={}",ex.getClass().getSimpleName());
            throw ex;
        }
    }
    @Transactional 
    public Session answer(UUID id,boolean accept,Jwt jwt) {
        try {
            var s=guard.check(id,jwt,false,true);
            if(guard.role(jwt)!=Role.MENTOR)throw SessionGuard.denied();
            if(s.getStatus()!=SessionStatus.RINGING||!Instant.now().isBefore(s.getRingingDeadline())||s.isSessionExpired())throw new ResponseStatusException(HttpStatus.CONFLICT);
            s.setStatus(accept?SessionStatus.ACTIVE:SessionStatus.DECLINED);
            if(accept)s.setStartedAt(Instant.now());
            else s.setEndedAt(Instant.now());
            var saved=repo.saveAndFlush(s);
            log.info("Session transition staged | sessionId={} status={}",saved.getId(),saved.getStatus());
            return view(saved);
        }
        catch(ResponseStatusException ex) {
            if(ex.getStatusCode().value()>=500) {
                log.error("answer failed | status={}",ex.getStatusCode().value());
            }
            else {
                log.debug("answer rejected | status={}",ex.getStatusCode().value());
            }
            throw ex;
        }
        catch(RuntimeException ex) {
            log.error("answer failed | exceptionType={}",ex.getClass().getSimpleName());
            throw ex;
        }
    }
    @Transactional 
    public Session end(UUID id,Jwt jwt) {
        try {
            var s=guard.check(id,jwt,false,true);
            if(s.getStatus()!=SessionStatus.ACTIVE&&s.getStatus()!=SessionStatus.RINGING)throw new ResponseStatusException(HttpStatus.CONFLICT);
            s.setStatus(SessionStatus.ENDED);
            s.setEndedAt(Instant.now());
            var saved=repo.saveAndFlush(s);
            log.info("Session transition staged | sessionId={} status={}",saved.getId(),saved.getStatus());
            return view(saved);
        }
        catch(ResponseStatusException ex) {
            if(ex.getStatusCode().value()>=500) {
                log.error("end failed | status={}",ex.getStatusCode().value());
            }
            else {
                log.debug("end rejected | status={}",ex.getStatusCode().value());
            }
            throw ex;
        }
        catch(RuntimeException ex) {
            log.error("end failed | exceptionType={}",ex.getClass().getSimpleName());
            throw ex;
        }
    }
}
