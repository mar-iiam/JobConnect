package com.example.jobconnect.exception;

import com.example.jobconnect.dto.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns exceptions thrown from controllers/services into the standard ApiResponse JSON.
 * Note: errors raised inside the security filter chain (missing/invalid token, URL-level
 * access rules) never reach this class; they are handled by the entry point and
 * access-denied handler configured in SecurityConfig.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Custom business exceptions (ApiException, ResourceNotFoundException, JobNotFoundException, ...)
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiResponse<Object>> handleApiException(ApiException ex) {
        return build(ex.getStatusCode(), ex.getMessage(), ex.getErrorCode(), null);
    }

    // @Valid failures: data holds a field -> message map
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(err -> errors.putIfAbsent(err.getField(), err.getDefaultMessage()));

        return build(400, "Validation failed for one or more fields", "VALIDATION_001", errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> handleUnreadable(HttpMessageNotReadableException ex) {
        return build(400,
                "Request body is missing, malformed, or has an invalid value (for example an unknown employmentType)",
                "VALIDATION_002", null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return build(400, "Invalid value for parameter '" + ex.getName() + "'", "VALIDATION_003", null);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgument(IllegalArgumentException ex) {
        return build(400, ex.getMessage(), "VALIDATION_004", null);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Object>> handleBadCredentials(BadCredentialsException ex) {
        return build(401, "Invalid username or password", "AUTH_001", null);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleUserNotFound(UsernameNotFoundException ex) {
        return build(404, ex.getMessage(), "AUTH_002", null);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Object>> handleAccessDenied(AccessDeniedException ex) {
        return build(403, "You do not have permission to access this resource", "AUTH_003", null);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Object>> handleAuthenticationException(AuthenticationException ex) {
        return build(401, "Authentication failed", "AUTH_004", null);
    }

    // Safety net: log the full stack trace, but never leak it to the client
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(Exception ex) {
        log.error("Unexpected error", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Internal server error", "SYS_001", null);
    }

    private ResponseEntity<ApiResponse<Object>> build(int status, String message, String errorCode, Object data) {
        ApiResponse<Object> body = ApiResponse.builder()
                .statusCode(status)
                .message(message)
                .errorCode(errorCode)
                .data(data)
                .build();
        return ResponseEntity.status(status).body(body);
    }
}
