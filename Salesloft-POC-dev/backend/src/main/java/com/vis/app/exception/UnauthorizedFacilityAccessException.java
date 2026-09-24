package com.vis.app.exception;

public class UnauthorizedFacilityAccessException extends RuntimeException {
    public UnauthorizedFacilityAccessException(String message) {
        super(message);
    }
}