package com.westminster.food_delivery.exception;

// Thrown when the request has invalid data (e.g. empty name) -> 400
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}