package com.example.jobconnect.security;

import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenServiceTest {

    private static final String SECRET = Base64.getEncoder()
            .encodeToString("test-secret-that-is-at-least-32-bytes-long!".getBytes());
    private static final String OTHER_SECRET = Base64.getEncoder()
            .encodeToString("another-secret-that-is-also-32-bytes-long!!".getBytes());

    @Test
    void validToken_returnsUsername() {
        TokenService jwt = new JwtTokenService(SECRET, 60_000);

        String token = jwt.generateToken("ahmed", List.of("EMPLOYER"));

        assertEquals(Optional.of("ahmed"), jwt.extractValidUsername(token));
    }

    @Test
    void sameSecret_tokenStillValidAfterRestart() {
        // simulates a restart / second instance: a new JwtTokenService built from the same secret
        String token = new JwtTokenService(SECRET, 60_000).generateToken("ahmed", List.of());

        assertEquals(Optional.of("ahmed"), new JwtTokenService(SECRET, 60_000).extractValidUsername(token));
    }

    @Test
    void tokenSignedWithDifferentSecret_isRejected() {
        String token = new JwtTokenService(OTHER_SECRET, 60_000).generateToken("ahmed", List.of());

        assertTrue(new JwtTokenService(SECRET, 60_000).extractValidUsername(token).isEmpty());
    }

    @Test
    void tamperedToken_isRejected() {
        TokenService jwt = new JwtTokenService(SECRET, 60_000);
        String token = jwt.generateToken("ahmed", List.of());
        String tampered = token.substring(0, token.length() - 2)
                + (token.endsWith("AA") ? "BB" : "AA");

        assertTrue(jwt.extractValidUsername(tampered).isEmpty());
    }

    @Test
    void expiredToken_isRejected() {
        TokenService jwt = new JwtTokenService(SECRET, -1_000); // already expired when issued

        String token = jwt.generateToken("ahmed", List.of());

        assertTrue(jwt.extractValidUsername(token).isEmpty());
    }

    @Test
    void garbageOrEmptyToken_isRejected() {
        TokenService jwt = new JwtTokenService(SECRET, 60_000);

        assertTrue(jwt.extractValidUsername("not-a-jwt").isEmpty());
        assertTrue(jwt.extractValidUsername("").isEmpty());
    }

    @Test
    void tooShortSecret_failsFastAtStartup() {
        String weak = Base64.getEncoder().encodeToString("short".getBytes());

        assertThrows(WeakKeyException.class, () -> new JwtTokenService(weak, 60_000));
    }
}
