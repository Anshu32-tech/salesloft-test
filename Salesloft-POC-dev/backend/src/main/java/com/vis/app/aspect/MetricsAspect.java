package com.vis.app.aspect;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Aspect
@Component
public class MetricsAspect {

    private final MeterRegistry meterRegistry;

    public MetricsAspect(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @Around("execution(* com.vis.app.service..*.generate*(..))")
    public Object measureRosterGeneration(ProceedingJoinPoint joinPoint) throws Throwable {
        Timer.Sample sample = Timer.start(meterRegistry);
        
        try {
            Object result = joinPoint.proceed();
            sample.stop(Timer.builder("roster.generation.duration")
                .description("Time taken to generate roster")
                .tag("method", joinPoint.getSignature().getName())
                .tag("status", "success")
                .register(meterRegistry));
            
            return result;
        } catch (Exception ex) {
            sample.stop(Timer.builder("roster.generation.duration")
                .description("Time taken to generate roster")
                .tag("method", joinPoint.getSignature().getName())
                .tag("status", "failure")
                .register(meterRegistry));
            
            throw ex;
        }
    }

    @Around("execution(* com.vis.app.service..*.*compliance*(..))")
    public Object measureComplianceValidation(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            Object result = joinPoint.proceed();
            
            Counter.builder("compliance.validation.total")
                .description("Total compliance validations")
                .tag("method", joinPoint.getSignature().getName())
                .tag("status", "success")
                .register(meterRegistry)
                .increment();
            
            return result;
        } catch (Exception ex) {
            Counter.builder("compliance.violation.total")
                .description("Total compliance violations detected")
                .tag("method", joinPoint.getSignature().getName())
                .tag("violation_type", ex.getClass().getSimpleName())
                .register(meterRegistry)
                .increment();
            
            throw ex;
        }
    }

    @Around("execution(* com.vis.app.service..*.*overlap*(..))")
    public Object measureOverlapDetection(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            Object result = joinPoint.proceed();
            
            Counter.builder("overlap.check.total")
                .description("Total overlap checks")
                .tag("method", joinPoint.getSignature().getName())
                .tag("status", "success")
                .register(meterRegistry)
                .increment();
            
            return result;
        } catch (Exception ex) {
            Counter.builder("overlap.error.total")
                .description("Total overlap errors detected")
                .tag("method", joinPoint.getSignature().getName())
                .tag("error_type", ex.getClass().getSimpleName())
                .register(meterRegistry)
                .increment();
            
            throw ex;
        }
    }

    @Around("execution(* com.vis.app.controller..*(..))")
    public Object measureApiLatency(ProceedingJoinPoint joinPoint) throws Throwable {
        Timer.Sample sample = Timer.start(meterRegistry);
        
        try {
            Object result = joinPoint.proceed();
            sample.stop(Timer.builder("api.latency")
                .description("API endpoint latency")
                .tag("endpoint", joinPoint.getSignature().getName())
                .tag("status", "success")
                .register(meterRegistry));
            
            return result;
        } catch (Exception ex) {
            sample.stop(Timer.builder("api.latency")
                .description("API endpoint latency")
                .tag("endpoint", joinPoint.getSignature().getName())
                .tag("status", "failure")
                .register(meterRegistry));
            
            throw ex;
        }
    }

    @Around("execution(* com.vis.app.service..*.*export*(..))")
    public Object measureExportResponseTime(ProceedingJoinPoint joinPoint) throws Throwable {
        Timer.Sample sample = Timer.start(meterRegistry);
        
        try {
            Object result = joinPoint.proceed();
            sample.stop(Timer.builder("export.response.time")
                .description("Time taken to export data")
                .tag("method", joinPoint.getSignature().getName())
                .tag("status", "success")
                .register(meterRegistry));
            
            return result;
        } catch (Exception ex) {
            sample.stop(Timer.builder("export.response.time")
                .description("Time taken to export data")
                .tag("method", joinPoint.getSignature().getName())
                .tag("status", "failure")
                .register(meterRegistry));
            
            throw ex;
        }
    }
}