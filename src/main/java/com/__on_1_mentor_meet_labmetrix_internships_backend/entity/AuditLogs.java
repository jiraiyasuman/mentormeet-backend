package com.__on_1_mentor_meet_labmetrix_internships_backend.entity;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.Immutable;
import org.springframework.context.annotation.Fallback;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.AuditAction;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.AuditOutcome;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Immutable
@Table(name="audit_logs",indexes = {@Index(name="idx_audit_entity",columnList = "entity_name,entity_id")
,@Index(name="idx_audit_time",columnList = "change_time")
})
public class AuditLogs extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID auditId;
	@Column(name = "entity_name",nullable = false,updatable = false)
	private String entityName;
	@Column(name="entity_id",nullable = false,updatable = false)
	private String entityId;
	@Enumerated(EnumType.STRING)
	@Column(name="audit_action",nullable = false,updatable = false)
	private AuditAction auditAction;
	@Enumerated(EnumType.STRING)
	@Column(
	    name = "audit_outcome",
	    nullable = false,
	    updatable = false
	)
	private AuditOutcome auditOutcome;
	@Column(name="changed_by",nullable = false,updatable = false)
	private String changedBy;
	@Column(name="change_time",nullable = false,updatable = false)
	private String changeTime;
	@Column(name="correlation_id",nullable = false,updatable = false)
	private String correlationId;
	@Column(name = "detail",nullable = false,updatable = false)
	private String detail;
	/**
	 * @param auditId
	 * @param entityName
	 * @param entityId
	 * @param auditAction
	 * @param auditOutcome
	 * @param changedBy
	 * @param changeTime
	 * @param correlationId
	 * @param detail
	 */
	public AuditLogs(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version,
			UUID auditId, String entityName, String entityId, AuditAction auditAction, AuditOutcome auditOutcome,
			String changedBy, String changeTime, String correlationId, String detail) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		this.auditId = auditId;
		this.entityName = entityName;
		this.entityId = entityId;
		this.auditAction = auditAction;
		this.auditOutcome = auditOutcome;
		this.changedBy = changedBy;
		this.changeTime = changeTime;
		this.correlationId = correlationId;
		this.detail = detail;
	}
	private AuditLogs() {
		super();
		// TODO Auto-generated constructor stub
	}
	public AuditLogs(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		// TODO Auto-generated constructor stub
	}
	@Override
	public String toString() {
		return "AuditLogs [auditId=" + auditId + ", entityName=" + entityName + ", entityId=" + entityId
				+ ", auditAction=" + auditAction + ", auditOutcome=" + auditOutcome + ", changedBy=" + changedBy
				+ ", changeTime=" + changeTime + ", correlationId=" + correlationId + ", detail=" + detail + "]";
	}
}
