package com.vis.app.aspect;

import com.vis.app.filter.CorrelationIdFilter;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.regex.Pattern;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);
    
    private static final Pattern SENSITIVE_PATTERN = Pattern.compile(
        "(password|token|secret|api[_-]?key|authorization|ssn|credit[_-]?card)",
        Pattern.CASE_INSENSITIVE
    );

    @Around("execution(* com.vis.app.service..*(..))")
    public Object logServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        String correlationId = CorrelationIdFilter.getCorrelationId();
        String methodName = joinPoint.getSignature().toShortString();
        
        long startTime = System.currentTimeMillis();
        
        logger.info("Service method entry - correlationId: {}, method: {}, args: {}", 
            correlationId, 
            methodName,
            redactSensitiveArgs(joinPoint.getArgs()));

        Object result;
        try {
            result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            
            logger.info("Service method exit - correlationId: {}, method: {}, executionTime: {}ms, success: true", 
                correlationId, 
                methodName,
                executionTime);
            
            return result;
        } catch (Exception ex) {
            long executionTime = System.currentTimeMillis() - startTime;
            
            logger.error("Service method error - correlationId: {}, method: {}, executionTime: {}ms, error: {}", 
                correlationId, 
                methodName,
                executionTime,
                ex.getClass().getSimpleName());
            
            throw ex;
        }
    }

    private String redactSensitiveArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < args.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            
            Object arg = args[i];
            if (arg == null) {
                sb.append("null");
            } else {
                String argString = arg.toString();
                if (SENSITIVE_PATTERN.matcher(argString).find()) {
                    sb.append("***REDACTED***");
                } else {
                    sb.append(argString);
                }
            }
        }
        sb.append("]");
        return sb.toString();
    }
}