package com.vis.exception;

public class AlreadyDecidedException extends RuntimeException {
    public AlreadyDecidedException(String message) {
        super(message);
    }
}
