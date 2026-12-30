package com.pulseapi.exception;

/** Thrown when a request is well-formed but its values make no sense together. Mapped to 400. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
