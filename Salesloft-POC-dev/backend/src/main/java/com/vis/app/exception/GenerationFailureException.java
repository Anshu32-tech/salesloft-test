package com.vis.app.exception;

public class GenerationFailureException extends RuntimeException {

    public enum FailureType {
        ORCHESTRATION_UNAVAILABLE,
        PREREQUISITE_DATA_INADEQUATE
    }

    private final FailureType failureType;

    public GenerationFailureException(String message, FailureType failureType) {
        super(message);
        this.failureType = failureType;
    }

    public GenerationFailureException(String message, FailureType failureType, Throwable cause) {
        super(message, cause);
        this.failureType = failureType;
    }

    public FailureType getFailureType() {
        return failureType;
    }
}