package com.__on_1_mentor_meet_labmetrix_internships_backend.aspect;

import java.time.Instant;
import java.util.UUID;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import org.springframework.core.annotation.Order;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.AuditLogs;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.AuditOutcome;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.AuditLogsService;
import com.__on_1_mentor_meet_labmetrix_internships_backend.aspect.*;
import lombok.extern.slf4j.Slf4j;

@Aspect
@Component
@Slf4j
@Order(30)
public class AuditAspect {

	private final AuditLogsService writer;
	private Logger log = LoggerFactory.getLogger(AuditAspect.class);

	// Manual constructor injection
	public AuditAspect(AuditLogsService writer) {
		this.writer = writer;
	}

	@Around("@annotation(auditable)")
	public Object audit(ProceedingJoinPoint jp, Auditable auditable) throws Throwable {

		String actor = actor();

		String trace = MDC.get("correlationId");

		final String correlation = trace == null || trace.isBlank() ? UUID.randomUUID().toString() : trace;

		int index = auditable.entityIdArgument();

		Object[] args = jp.getArgs();

		String id = index >= 0 && index < args.length && args[index] instanceof UUID uuid ? uuid.toString() : "N/A";

		String method = jp.getSignature().toShortString();

		Object result;

		try {

			result = jp.proceed();

		} catch (Throwable ex) {

			persist(auditable, id, actor, correlation, AuditOutcome.FAILURE,
					method + " | " + ex.getClass().getSimpleName());

			throw ex;
		}

		if (TransactionSynchronizationManager.isActualTransactionActive()
				&& TransactionSynchronizationManager.isSynchronizationActive()) {

			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {

				@Override
				public void afterCompletion(int status) {

					AuditOutcome outcome = status == STATUS_COMMITTED ? AuditOutcome.SUCCESS : AuditOutcome.FAILURE;

					persist(auditable, id, actor, correlation, outcome, method);
				}
			});

		} else {

			persist(auditable, id, actor, correlation, AuditOutcome.SUCCESS, method);
		}

		return result;
	}

	private void persist(Auditable auditable, String id, String actor, String correlation, AuditOutcome outcome,
			String detail) {

		try {

			Instant now = Instant.now();

			AuditLogs auditLogs = new AuditLogs(now, now, actor, actor, null, null, auditable.entityName(), id,
					auditable.action(), outcome, actor, now.toString(), correlation, detail);

			writer.record(auditLogs);

		} catch (RuntimeException ex) {

			log.error("Audit write failed | action={} | type={}", auditable.action(), ex.getClass().getSimpleName(),
					ex);
		}
	}

	private String actor() {

		var auth = SecurityContextHolder.getContext().getAuthentication();

		if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof Jwt jwt) {

			try {

				String role = jwt.getClaimAsString("role");

				String userId = jwt.getClaimAsString("userId");

				if (("MENTOR".equals(role) || "STUDENT".equals(role)) && userId != null) {

					return role + ":" + UUID.fromString(userId);
				}

			} catch (RuntimeException ex) {

				log.debug("Unable to resolve audit actor: {}", ex.getClass().getSimpleName());
			}
		}

		return "ANONYMOUS_OR_SYSTEM";
	}
}