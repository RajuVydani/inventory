package com.company.order.exception;

/**
 * Thrown when a request is invalid (400 Bad Request).
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}

