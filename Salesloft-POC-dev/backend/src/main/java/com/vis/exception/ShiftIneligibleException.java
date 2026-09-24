package com.vis.exception;

public class ShiftIneligibleException extends RuntimeException {
    
    public ShiftIneligibleException(String message) {
        super(message);
    }
    
    public ShiftIneligibleException(String message, Throwable cause) {
        super(message, cause);
    }
}