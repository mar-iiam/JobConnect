package com.example.jobconnect.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Component
public class JwtUtil {

    private final Key key;
    private final long jwtExpirationMs;
    private final JwtParser parser;

    /**
     * @param secret       Base64-encoded HMAC secret (jwt.secret). Must decode to at least
     *                     32 bytes, otherwise Keys.hmacShaKeyFor fails at startup (fail fast).
     *                     Fixed across restarts and instances, so issued tokens stay valid.
     * @param expirationMs token lifetime in milliseconds (jwt.expiration-ms)
     */
    public JwtUtil(@Value("${jwt.secret}") String secret,
                   @Value("${jwt.expiration-ms:3600000}") long expirationMs) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.jwtExpirationMs = expirationMs;
        this.parser = Jwts.parserBuilder().setSigningKey(key).build();
    }

    public String generateToken(String username, List<String> roles) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(username)
                .claim("roles", roles)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + jwtExpirationMs))
                .signWith(key)
                .compact();
    }

    /**
     * Parses the token once, verifying signature and expiry in the same step.
     *
     * @return the username (subject) if the token is valid, empty if it is
     *         tampered with, expired, malformed or has no subject
     */
    public Optional<String> extractValidUsername(String token) {
        try {
            Claims claims = parser.parseClaimsJws(token).getBody();
            return Optional.ofNullable(claims.getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
