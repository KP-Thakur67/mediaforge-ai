package com.mediaforge.backend.common.exception;

/**
 * Thrown when attempting to create a resource that violates a
 * uniqueness constraint (e.g. duplicate email). Handled by
 * GlobalExceptionHandler -> HTTP 409.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }

    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s already exists with %s: '%s'", resourceName, fieldName, fieldValue));
    }
}