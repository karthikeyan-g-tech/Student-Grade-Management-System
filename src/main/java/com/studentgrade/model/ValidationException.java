package com.studentgrade.model;

/**
 * Domain exception thrown when user input or entity state fails validation.
 */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
