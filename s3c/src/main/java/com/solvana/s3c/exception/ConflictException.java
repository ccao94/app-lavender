package com.solvana.s3c.exception;

// Thrown when a request is valid but not allowed in the current state of the data,
// for example closing an alert that was never acknowledged. Mapped to 409 Conflict.
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
