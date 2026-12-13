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
public class ExecutionRunServiceImpl implements ExecutionRunService {
	private Logger log = LoggerFactory.getLogger(CodeDocumentServiceImpl.class);
	private final ExecutionRunRepository repo;
    private final SessionGuard guard;
    @Autowired
    public ExecutionRunServiceImpl(ExecutionRunRepository repo, SessionGuard guard) {
		super();
		this.repo = repo;
		this.guard = guard;
	}
	private Run view(ExecutionRun r) {
        return new Run(r.getId(),r.getStatus(),r.getOutput(),r.getExitCode());
    }
    @Transactional 
    public Run queue(UUID session,CodeLanguage language,Jwt jwt) {
        try {
            var s=guard.check(session,jwt,true,true);
            if(language==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            if(repo.countBySession_IdAndStatus(session,RunStatus.QUEUED)+repo.countBySession_IdAndStatus(session,RunStatus.RUNNING)>=3)throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
            var r=new ExecutionRun();
            r.setSession(s);
            r.setLanguage(language);
            if(guard.role(jwt)==Role.MENTOR)r.setRequestedByMentor(s.getMentor());
            else r.setRequestedByStudent(s.getStudent());
            var saved=repo.saveAndFlush(r);
            log.info("Execution queued for commit | runId={}",saved.getId());
            return view(saved);
        }
        catch(ResponseStatusException ex) {
            if(ex.getStatusCode().value()>=500) {
                log.error("queue failed | status={}",ex.getStatusCode().value());
            }
            else {
                log.debug("queue rejected | status={}",ex.getStatusCode().value());
            }
            throw ex;
        }
        catch(RuntimeException ex) {
            log.error("queue failed | exceptionType={}",ex.getClass().getSimpleName());
            throw ex;
        }
    }
    @Transactional(readOnly=true) 
    public Run get(UUID id,Jwt jwt) {
        try {
            var r=repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
            guard.check(r.getSession().getId(),jwt,false,false);
            return view(r);
        }
        catch(ResponseStatusException ex) {
            if(ex.getStatusCode().value()>=500) {
                log.error("get failed | status={}",ex.getStatusCode().value());
            }
            else {
                log.debug("get rejected | status={}",ex.getStatusCode().value());
            }
            throw ex;
        }
        catch(RuntimeException ex) {
            log.error("get failed | exceptionType={}",ex.getClass().getSimpleName());
            throw ex;
        }
    }
}
