package com.vis.app.exception;

import com.vis.app.filter.CorrelationIdFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

@Component("appGlobalExceptionHandler")
@RestControllerAdvice
@Order(2)
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    private static final Pattern SENSITIVE_PATTERN = Pattern.compile(
        "(password|token|secret|api[_-]?key|authorization|ssn|credit[_-]?card)\\s*[:=]\\s*[^\\s,}]+",
        Pattern.CASE_INSENSITIVE
    );

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex, WebRequest request) {
        
        String correlationId = CorrelationIdFilter.getCorrelationId();
        Map<String, String> errors = new HashMap<>();
        
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        logger.error("Validation error - correlationId: {}, errors: {}, endpoint: {}", 
            correlationId, 
            redactSensitiveData(errors.toString()),
            request.getDescription(false));

        ErrorResponse errorResponse = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(),
            "Validation Failed",
            errors.toString(),
            correlationId,
            "VALIDATION_ERROR"
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            BadCredentialsException ex, WebRequest request) {
        
        String correlationId = CorrelationIdFilter.getCorrelationId();
        
        logger.error("Authentication failure - correlationId: {}, endpoint: {}, errorClass: {}", 
            correlationId,
            request.getDescription(false),
            ex.getClass().getSimpleName());

        ErrorResponse errorResponse = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.UNAUTHORIZED.value(),
            "Authentication Failed",
            "Invalid credentials",
            correlationId,
            "AUTH_FAILURE"
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException ex, WebRequest request) {
        
        String correlationId = CorrelationIdFilter.getCorrelationId();
        
        logger.error("Authorization failure - correlationId: {}, endpoint: {}, errorClass: {}", 
            correlationId,
            request.getDescription(false),
            ex.getClass().getSimpleName());

        ErrorResponse errorResponse = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.FORBIDDEN.value(),
            "Access Denied",
            "Insufficient permissions",
            correlationId,
            "AUTHORIZATION_FAILURE"
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex, WebRequest request) {
        
        String correlationId = CorrelationIdFilter.getCorrelationId();
        
        logger.error("Business logic error - correlationId: {}, message: {}, endpoint: {}", 
            correlationId,
            redactSensitiveData(ex.getMessage()),
            request.getDescription(false));

        ErrorResponse errorResponse = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(),
            "Invalid Request",
            redactSensitiveData(ex.getMessage()),
            correlationId,
            "BUSINESS_LOGIC_ERROR"
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            Exception ex, WebRequest request) {
        
        String correlationId = CorrelationIdFilter.getCorrelationId();
        
        logger.error("Unexpected error - correlationId: {}, errorClass: {}, message: {}, endpoint: {}", 
            correlationId,
            ex.getClass().getSimpleName(),
            redactSensitiveData(ex.getMessage()),
            request.getDescription(false),
            ex);

        ErrorResponse errorResponse = new ErrorResponse(
            LocalDateTime.now(),
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Internal Server Error",
            "An unexpected error occurred",
            correlationId,
            "INTERNAL_ERROR"
        );

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private String redactSensitiveData(String message) {
        if (message == null) {
            return null;
        }
        return SENSITIVE_PATTERN.matcher(message).replaceAll("$1=***REDACTED***");
    }

    public static class ErrorResponse {
        private LocalDateTime timestamp;
        private int status;
        private String error;
        private String message;
        private String correlationId;
        private String errorCode;

        public ErrorResponse(LocalDateTime timestamp, int status, String error, 
                           String message, String correlationId, String errorCode) {
            this.timestamp = timestamp;
            this.status = status;
            this.error = error;
            this.message = message;
            this.correlationId = correlationId;
            this.errorCode = errorCode;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }

        public int getStatus() {
            return status;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public String getError() {
            return error;
        }

        public void setError(String error) {
            this.error = error;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getCorrelationId() {
            return correlationId;
        }

        public void setCorrelationId(String correlationId) {
            this.correlationId = correlationId;
        }

        public String getErrorCode() {
            return errorCode;
        }

        public void setErrorCode(String errorCode) {
            this.errorCode = errorCode;
        }
    }
}