package com.vis.exception;

public class RosterNotFoundException extends RuntimeException {
    
    public RosterNotFoundException(String message) {
        super(message);
    }
}