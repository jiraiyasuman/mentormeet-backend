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
public class CodeDocumentServiceImpl implements CodeDocumentService {
	private Logger log = LoggerFactory.getLogger(CodeDocumentServiceImpl.class);
	private final CodeDocumentRepository repo;
    private final SessionGuard guard;
    @Autowired
    public CodeDocumentServiceImpl(CodeDocumentRepository repo, SessionGuard guard) {
		super();
		this.repo = repo;
		this.guard = guard;
	}
	private Code view(CodeDocument d) {
        return new Code(d.getId(),d.getLanguage(),d.getSnapshot(),d.getRevision());
    }
    @Transactional(readOnly=true) 
    public Code get(UUID session,Jwt jwt) {
        try {
            guard.check(session,jwt,false,false);
            return view(repo.findBySession_Id(session).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND)));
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
    @Transactional 
    public Code save(UUID session,CodeLanguage language,byte[] snapshot,long expectedRevision,Jwt jwt) {
        try {
            var s=guard.check(session,jwt,true,true);
            if(s.isEditorLocked()&&guard.role(jwt)==Role.STUDENT)throw SessionGuard.denied();
            if(snapshot==null||snapshot.length>1048576||language==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            var d=repo.findBySession_Id(session).orElseGet(()-> {
                var x=new CodeDocument();
                x.setSession(s);
                x.setLanguage(language);
                return x;
            });
            if(d.getRevision()!=expectedRevision||d.getLanguage()!=language)throw new ResponseStatusException(HttpStatus.CONFLICT);
            d.setSnapshot(snapshot);
            d.setRevision(expectedRevision+1);
            var saved=repo.saveAndFlush(d);
            log.debug("Editor snapshot staged | revision={}",saved.getRevision());
            return view(saved);
        }
        catch(ResponseStatusException ex) {
            if(ex.getStatusCode().value()>=500) {
                log.error("save failed | status={}",ex.getStatusCode().value());
            }
            else {
                log.debug("save rejected | status={}",ex.getStatusCode().value());
            }
            throw ex;
        }
        catch(RuntimeException ex) {
            log.error("save failed | exceptionType={}",ex.getClass().getSimpleName());
            throw ex;
        }
    }
}
