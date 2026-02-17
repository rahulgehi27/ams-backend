package com.ams.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown for business-rule violations (e.g. duplicate email, invalid state transition).
 * Mapped to HTTP 409 (Conflict) by the global exception handler.
 */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(String message) {
        super(message);
        this.status = HttpStatus.CONFLICT;
    }

    public BusinessException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
