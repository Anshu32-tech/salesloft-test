package com.vis.exception;

public class ShiftNotOwnedException extends RuntimeException {
    
    public ShiftNotOwnedException(String message) {
        super(message);
    }
    
    public ShiftNotOwnedException(String message, Throwable cause) {
        super(message, cause);
    }
}