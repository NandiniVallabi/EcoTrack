package com.ecotrack.exception;

/**
 * Thrown when attempting to create a resource that already exists.
 * Maps to HTTP 409 Conflict via GlobalExceptionHandler.
 */
public class DuplicateResourceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DuplicateResourceException(String message) {
        super(message);
    }
}
