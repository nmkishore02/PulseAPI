package com.pulseapi.exception;

/** Thrown when a value that must be unique is already taken. Mapped to 409. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String resource, String field, String value) {
        super(resource + " with " + field + " '" + value + "' already exists");
    }
}
