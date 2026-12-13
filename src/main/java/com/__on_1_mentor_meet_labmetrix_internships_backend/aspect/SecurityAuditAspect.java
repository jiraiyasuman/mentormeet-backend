package com.__on_1_mentor_meet_labmetrix_internships_backend.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
@Aspect @Component @Slf4j @Order(0)
public class SecurityAuditAspect {
	Logger log = LoggerFactory.getLogger(SecurityAuditAspect.class);
    @AfterThrowing(pointcut="execution(public * com.__on_1_mentor_meet_labmetrix_internships_backend.service..*(..))",throwing="ex")
    public void rejected(JoinPoint jp,Throwable ex) {
        if(ex instanceof AccessDeniedException || ex instanceof AuthenticationException ||
           (ex instanceof ResponseStatusException r && (r.getStatusCode().value()==401 || r.getStatusCode().value()==403)))
            log.warn("Security rejection | method={} | type={}",jp.getSignature().toShortString(),ex.getClass().getSimpleName());
    }
}