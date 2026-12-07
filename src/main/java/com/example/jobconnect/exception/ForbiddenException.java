package com.example.jobconnect.exception;

/**
 * The user is authenticated but a business rule forbids the action
 * (e.g. editing another employer's job). Always maps to HTTP 403.
 *
 * Used instead of Spring Security's AccessDeniedException so the service layer
 * does not depend on the security framework.
 */
public class ForbiddenException extends ApiException {

    public ForbiddenException(String message) {
        super(403, message, "AUTH_003");
    }
}
