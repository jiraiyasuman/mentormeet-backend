package com.__on_1_mentor_meet_labmetrix_internships_backend.repository;

import java.time.Instant;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.AuditLogs;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.AuditAction;
@Repository
public interface AuditLogsRepository extends JpaRepository<AuditLogs, UUID>{

	Page<AuditLogs> findByEntityNameAndEntityIdOrderByCreatedAtDesc(String entityName, String entityId, Pageable pageable);
	
	Page<AuditLogs> findByChangedByOrderByCreatedAtDesc(String changedBy,Pageable pageable);
	
	Page<AuditLogs> findByCorrelationId(String correlationId, Pageable pageable);
	
	Page<AuditLogs> findByAuditAction(AuditAction action,Pageable pageable);
	
	Page<AuditLogs> findByCreatedAtBetween(Instant from,Instant to,Pageable pageable);
	
	
}
