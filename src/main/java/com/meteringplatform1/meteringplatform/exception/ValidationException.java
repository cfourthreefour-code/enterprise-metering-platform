package com.meteringplatform1.meteringplatform.exception;

import java.util.List;

/**
 * Exception thrown when validation fails
 */
public class ValidationException extends RuntimeException {

    private final List<String> validationErrors;

    public ValidationException(String message) {
        super(message);
        this.validationErrors = null;
    }

    public ValidationException(String message, List<String> validationErrors) {
        super(message);
        this.validationErrors = validationErrors;
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
        this.validationErrors = null;
    }

    public List<String> getValidationErrors() {
        return validationErrors;
    }
}
