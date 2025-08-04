package com.payilagam.invoicesystem.response;

import java.time.LocalDateTime;

//import java.time.LocalDateTime;

/**
 * A generic wrapper class used to return a consistent API response format.
 *
 * @param <T> the type of data being returned (e.g., Student, Course, etc.)
 */
public class ApiResponse<T> {

    private int status;            // "success", "error", etc.
   
    private String message;           // Custom message like "Student created successfully"
    private T data;                   // The actual data object
    private LocalDateTime timestamp;  // Timestamp of the response

    // Constructor
    public ApiResponse(int status, String message, T data) {
        this.status = status;
        
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now(); // Auto-generated at the moment of response creation
    }

    // Getters and setters
    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

	

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}