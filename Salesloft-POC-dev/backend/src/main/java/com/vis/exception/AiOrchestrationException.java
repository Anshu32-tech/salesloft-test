package com.vis.exception;

public class AiOrchestrationException extends RuntimeException {

    private final String correlationId;
    private final String failureClassification;

    public AiOrchestrationException(String message, String correlationId, String failureClassification) {
        super(message);
        this.correlationId = correlationId;
        this.failureClassification = failureClassification;
    }

    public AiOrchestrationException(String message, String correlationId, String failureClassification, Throwable cause) {
        super(message, cause);
        this.correlationId = correlationId;
        this.failureClassification = failureClassification;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public String getFailureClassification() {
        return failureClassification;
    }
}