package com.mediaforge.backend.common.exception;

/**
 * Thrown when reading or writing a file on disk fails.
 * Handled by GlobalExceptionHandler -> HTTP 500.
 */
public class FileStorageException extends RuntimeException {

    public FileStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}