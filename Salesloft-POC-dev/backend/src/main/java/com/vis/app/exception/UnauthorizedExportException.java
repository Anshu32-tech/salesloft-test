package com.vis.app.exception;

public class UnauthorizedExportException extends RuntimeException {

    public UnauthorizedExportException(String message) {
        super(message);
    }

    public UnauthorizedExportException(String message, Throwable cause) {
        super(message, cause);
    }
}