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
 */
public final class SecurityErrorResponseWriter {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private SecurityErrorResponseWriter() {
    }

    /** No token, malformed/expired token, or token for a user that no longer exists -> 401. */
    public static AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, ex) ->
                write(response, 401, "Authentication required: missing or invalid token", "AUTH_005");
    }

    /** Authenticated, but URL-level rules forbid this request -> 403. */
    public static AccessDeniedHandler accessDeniedHandler() {
        return (request, response, ex) ->
                write(response, 403, "You do not have permission to access this resource", "AUTH_003");
    }

    private static void write(HttpServletResponse response, int status, String message, String errorCode)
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
        MAPPER.writeValue(response.getOutputStream(), body);
    }
}
