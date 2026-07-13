package com.mediaforge.backend.common.exception;

/**
 * Thrown for generic invalid-request conditions that are not
 * covered by Bean Validation. Handled by GlobalExceptionHandler -> HTTP 400.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}