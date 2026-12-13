package com.__on_1_mentor_meet_labmetrix_internships_backend.aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.AuditLogs;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.AuditLogsRepository;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.AuditLogsService;
@Service
@Slf4j
public class AuditLogsServiceImpl implements AuditLogsService {
    private final AuditLogsRepository repo;
    @Autowired
    public AuditLogsServiceImpl(AuditLogsRepository repo) {
		super();
		this.repo = repo;
		
	}
	private Logger log = LoggerFactory.getLogger(AuditLogsServiceImpl.class);
    @Override
    @Transactional(propagation=Propagation.REQUIRES_NEW)
    public void record(AuditLogs audit) {
        repo.saveAndFlush(audit);
        log.debug("Audit record flushed; commit pending");
    }
}

