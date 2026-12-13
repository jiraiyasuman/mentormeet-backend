package com.__on_1_mentor_meet_labmetrix_internships_backend.aspect;

import java.util.concurrent.TimeUnit;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Aspect
@Component
public class PerformanceAspect {

    private final MeterRegistry meterRegistry;

    private final long slowMethodThresholdMs;
    
    private Logger log = LoggerFactory.getLogger(PerformanceAspect.class);

    public PerformanceAspect(
            MeterRegistry meterRegistry,
            @Value("${app.aop.slow-method-threshold-ms:1000}")
            long slowMethodThresholdMs) {

        this.meterRegistry = meterRegistry;
        this.slowMethodThresholdMs = slowMethodThresholdMs;
    }

    @Around(
        "execution(* com.__on_1_mentor_meet_labmetrix_internships_backend.service.impl..*(..))"
    )
    public Object monitorPerformance(
            ProceedingJoinPoint joinPoint) throws Throwable {

        long startTime = System.nanoTime();

        String className = joinPoint.getSignature()
                .getDeclaringType().getSimpleName();

        String methodName = joinPoint.getSignature().getName();

        try {

            return joinPoint.proceed();

        } finally {

            long durationNanos = System.nanoTime() - startTime;

            long durationMs = TimeUnit.NANOSECONDS
                    .toMillis(durationNanos);

            meterRegistry.timer(
                    "application.service.execution",
                    "class", className,
                    "method", methodName
            ).record(durationNanos, TimeUnit.NANOSECONDS);

            if (durationMs >= slowMethodThresholdMs) {

                log.warn(
                    "Slow method detected: {}.{} executed in {} ms",
                    className,
                    methodName,
                    durationMs
                );

            } else {

                log.debug(
                    "{}.{} executed in {} ms",
                    className,
                    methodName,
                    durationMs
                );
            }
        }
    }
}