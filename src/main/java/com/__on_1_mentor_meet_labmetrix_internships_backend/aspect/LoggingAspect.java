package com.__on_1_mentor_meet_labmetrix_internships_backend.aspect;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;
import lombok.extern.slf4j.Slf4j;
@Aspect 
@Component 
@Slf4j 
@Order(10)
public class LoggingAspect {
	
	private Logger log = LoggerFactory.getLogger(LoggingAspect.class);
    @Pointcut("(execution(public * com.__on_1_mentor_meet_labmetrix_internships_backend.service..*(..)) || execution(public * com.__on_1_mentor_meet_labmetrix_internships_backend.controller..*(..))) && !within(com.__on_1_mentor_meet_labmetrix_internships_backend.service.impl.AuditLogsServiceImpl)")
    public void application() {}
    @Before("application()")
    public void before(JoinPoint jp) {
    	log.debug("Started {}", jp.getSignature().toShortString()); 
    	}
    @AfterReturning("application()")
    public void returned(JoinPoint jp) {
    	log.debug("Returned {}", jp.getSignature().toShortString()); 
    	}
    @AfterThrowing(pointcut="application()", throwing="error")
    public void failed(JoinPoint jp, Throwable error) {
        log.debug("Failed {} | type={}", jp.getSignature().toShortString(), error.getClass().getSimpleName());
    }
}

