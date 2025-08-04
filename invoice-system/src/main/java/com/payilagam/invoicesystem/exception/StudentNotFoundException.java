package com.payilagam.invoicesystem.exception;

/**
 * Exception thrown when a Student entity is not found in the database.
 */
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException() {
        super();
    }

    public StudentNotFoundException(String message) {
        super(message);
    }
}