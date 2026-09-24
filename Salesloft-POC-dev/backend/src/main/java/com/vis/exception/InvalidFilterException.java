package com.vis.exception;

/**
 * Exception thrown when filter parameters are syntactically invalid.
 * Results in 400 Bad Request response.
 */
public class InvalidFilterException extends RuntimeException {

    public InvalidFilterException(String message) {
        super(message);
    }

    public InvalidFilterException(String message, Throwable cause) {
        super(message, cause);
    }
}