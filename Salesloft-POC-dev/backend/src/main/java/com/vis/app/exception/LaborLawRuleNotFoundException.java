package com.vis.app.exception;

public class LaborLawRuleNotFoundException extends RuntimeException {
    
    public LaborLawRuleNotFoundException(String message) {
        super(message);
    }

    public LaborLawRuleNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}