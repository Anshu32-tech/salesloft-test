package com.vis.exception;

/**
 * Exception thrown when filter values are outside supported range.
 * Results in 422 Unprocessable Entity response.
 */
public class FilterOutOfRangeException extends RuntimeException {

    public FilterOutOfRangeException(String message) {
        super(message);
    }

    public FilterOutOfRangeException(String message, Throwable cause) {
        super(message, cause);
    }
}