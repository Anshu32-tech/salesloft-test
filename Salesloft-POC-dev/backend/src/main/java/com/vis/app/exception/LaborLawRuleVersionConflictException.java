package com.vis.app.exception;

public class LaborLawRuleVersionConflictException extends RuntimeException {
    
    public LaborLawRuleVersionConflictException(String message) {
        super(message);
    }

    public LaborLawRuleVersionConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}