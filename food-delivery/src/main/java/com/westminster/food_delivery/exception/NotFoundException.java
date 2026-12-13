package com.westminster.food_delivery.exception;

// Thrown when something (e.g. a restaurant ID) does not exist -> 404
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}