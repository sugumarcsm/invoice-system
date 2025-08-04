package com.payilagam.invoicesystem.exception;

/**
 * Exception thrown when a phone number is invalid
 * (e.g., does not have exactly 10 digits).
 */
public class InvalidPhoneNumberException extends RuntimeException {
    
    public InvalidPhoneNumberException() {
        super();
    }

    public InvalidPhoneNumberException(String message) {
        super(message);
    }

    public InvalidPhoneNumberException(String message, Throwable cause) {
        super(message, cause);
    }
}