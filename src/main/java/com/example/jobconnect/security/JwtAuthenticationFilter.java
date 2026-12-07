package com.example.jobconnect.security;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * Authenticates requests that carry "Authorization: Bearer <jwt>".
 * It never rejects a request itself: if the token is missing or invalid the
 * request simply continues unauthenticated, and the rules in SecurityConfig
 * decide (public endpoint -> allowed, protected endpoint -> 401 JSON).
 *
 * Registered only inside the Spring Security chain; SecurityConfig disables
 * Spring Boot's automatic servlet-filter registration of this @Component.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    // Abstractions only: any token format, any user store
    private final TokenService tokenService;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(TokenService tokenService,
                                   UserDetailsService userDetailsService) {
        this.tokenService = tokenService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // 1. No bearer token -> continue as anonymous
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Parse + verify the token once (signature and expiry)
        Optional<String> username = tokenService.extractValidUsername(authHeader.substring(BEARER_PREFIX.length()));

        // 3. Authenticate if the token is valid and nobody is authenticated yet
        if (username.isPresent() && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                // Roles are loaded from the DB, so role changes apply immediately
                UserDetails userDetails = userDetailsService.loadUserByUsername(username.get());

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (UsernameNotFoundException e) {
                // Token belongs to a user that no longer exists -> stay anonymous (401 later)
            }
        }

        filterChain.doFilter(request, response);
    }
}
