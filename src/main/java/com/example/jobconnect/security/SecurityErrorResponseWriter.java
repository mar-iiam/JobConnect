package com.example.jobconnect.security;

import com.example.jobconnect.dto.response.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Writes security-filter errors in the same ApiResponse JSON format that
 * GlobalExceptionHandler uses. Needed because exceptions raised inside the
 * filter chain never reach @RestControllerAdvice.
 *
 * Uses the application's ObjectMapper (injected), so security errors are
 * serialized with the same settings as every other response.
 */
public class SecurityErrorResponseWriter {

    private final ObjectMapper objectMapper;

    public SecurityErrorResponseWriter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /** No token, malformed/expired token, or token for a user that no longer exists -> 401. */
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, ex) ->
                write(response, 401, "Authentication required: missing or invalid token", "AUTH_005");
    }

    /** Authenticated, but URL-level rules forbid this request -> 403. */
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, ex) ->
                write(response, 403, "You do not have permission to access this resource", "AUTH_003");
    }

    private void write(HttpServletResponse response, int status, String message, String errorCode)
            throws IOException {
        ApiResponse<Object> body = ApiResponse.builder()
                .statusCode(status)
                .message(message)
                .errorCode(errorCode)
                .data(null)
                .build();

        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
