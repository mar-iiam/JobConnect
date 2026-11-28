package com.example.jobconnect.exception;

/**
 * Base class for "the thing you asked for does not exist" errors.
 * Always maps to HTTP 404 and is handled by GlobalExceptionHandler#handleApiException.
 */
public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String errorCode, String message) {
        super(404, message, errorCode);
    }
}
