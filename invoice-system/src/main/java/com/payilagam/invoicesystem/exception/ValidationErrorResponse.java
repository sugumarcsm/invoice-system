package com.payilagam.invoicesystem.exception;

import java.util.List;

public class ValidationErrorResponse extends ErrorResponse {
    public ValidationErrorResponse(int status, String error, String message, String path) {
		super(status, error, message, path);
		// TODO Auto-generated constructor stub
	}

	public List<String> getValidationErrors() {
		return validationErrors;
	}

	public void setValidationErrors(List<String> validationErrors) {
		this.validationErrors = validationErrors;
	}

	private List<String> validationErrors;
    // getters and setters
}