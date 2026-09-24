package com.vis.app.exception;

public class RosterNotFinalizedException extends RuntimeException {

    public RosterNotFinalizedException(String message) {
        super(message);
    }

    public RosterNotFinalizedException(String message, Throwable cause) {
        super(message, cause);
    }
}