package com.vis.exception;

public class AgentOutputValidationException extends RuntimeException {

    private final String correlationId;

    public AgentOutputValidationException(String message, String correlationId) {
        super(message);
        this.correlationId = correlationId;
    }

    public AgentOutputValidationException(String message, String correlationId, Throwable cause) {
        super(message, cause);
        this.correlationId = correlationId;
    }

    public String getCorrelationId() {
        return correlationId;
    }
}