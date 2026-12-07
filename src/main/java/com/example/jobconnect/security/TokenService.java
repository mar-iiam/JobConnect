package com.example.jobconnect.security;

import java.util.List;
import java.util.Optional;

/**
 * Issues and verifies access tokens.
 * AuthService and JwtAuthenticationFilter depend on this abstraction, not on
 * JWT, so the token technology can change without touching them.
 */
public interface TokenService {

    /** Creates a signed token for the user, carrying their role names (informational only). */
    String generateToken(String username, List<String> roles);

    /**
     * @return the username if the token is authentic and not expired;
     *         empty for tampered, expired, malformed or subject-less tokens
     */
    Optional<String> extractValidUsername(String token);
}
