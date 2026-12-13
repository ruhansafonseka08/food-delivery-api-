package com.westminster.food_delivery.exception;

// Thrown when a business rule is broken (e.g. courier already busy) -> 409
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}