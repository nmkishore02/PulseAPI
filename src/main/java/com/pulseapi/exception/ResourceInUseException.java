package com.pulseapi.exception;

/** Thrown when a record cannot be deleted because others still refer to it. Mapped to 409. */
public class ResourceInUseException extends RuntimeException {

    public ResourceInUseException(String message) {
        super(message);
    }
}
