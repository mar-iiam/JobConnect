package com.example.jobconnect.service;

import com.example.jobconnect.dto.request.LoginRequest;
import com.example.jobconnect.dto.request.RegisterRequest;
import com.example.jobconnect.dto.response.JwtResponse;
import com.example.jobconnect.event.UserLoggedInEvent;
import com.example.jobconnect.event.UserRegisteredEvent;
import com.example.jobconnect.exception.ApiException;
import com.example.jobconnect.model.entity.Role;
import com.example.jobconnect.model.entity.User;
import com.example.jobconnect.repository.jpa.RoleRepository;
import com.example.jobconnect.repository.jpa.UserRepository;
import com.example.jobconnect.security.CustomUserDetailsService;
import com.example.jobconnect.security.JwtUtil;
import com.example.jobconnect.service.profile.RoleProfileHandler;
import com.example.jobconnect.service.profile.RoleProfileHandlers;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Account use cases: registering a user and logging in.
 * Role-specific rules live in {@link RoleProfileHandler}s, so adding a role
 * does not change this class.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final RoleProfileHandlers profileHandlers;
    private final ApplicationEventPublisher events;

    @Transactional
    public void register(RegisterRequest request, String ipAddress) {

        // Only roles with a profile handler can be self-assigned (never ADMIN)
        RoleProfileHandler profileHandler = profileHandlers.forRole(request.getRole())
                .orElseThrow(() -> new ApiException(400,
                        "Role must be one of: " + profileHandlers.roleNames(), "ROLE_001"));

        // Check the role-specific fields before touching the database
        profileHandler.validateRegistration(request);

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApiException(409, "Email already exists", "USER_001");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ApiException(409, "Username already exists", "USER_002");
        }

        // A handler without a matching roles row is a deployment error, not a client error (-> 500)
        Role role = roleRepository.findByName(profileHandler.role())
                .orElseThrow(() -> new IllegalStateException(
                        "Role " + profileHandler.role() + " is missing from the roles table"));

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        user.getRoles().add(role);
        profileHandler.createProfile(user, request);

        // Cascade saves the role-specific profile
        userRepository.save(user);

        // save() assigns the generated id to this same instance
        events.publishEvent(new UserRegisteredEvent(
                user.getId(), user.getUsername(), user.getEmail(), ipAddress));
    }

    public JwtResponse login(LoginRequest request, String ipAddress) {

        // Throws BadCredentialsException (-> 401 via GlobalExceptionHandler) on a wrong password
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        events.publishEvent(new UserLoggedInEvent(request.username(), ipAddress));

        String token = jwtUtil.generateToken(authentication.getName(), roleNames(authentication));

        return new JwtResponse(token);
    }

    /**
     * The "roles" claim is informational (e.g. for the front-end to show/hide UI);
     * the server reloads roles from the DB on each request. Strip the internal
     * ROLE_ prefix so clients see plain names like "EMPLOYER".
     */
    private List<String> roleNames(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.startsWith(CustomUserDetailsService.ROLE_PREFIX)
                        ? a.substring(CustomUserDetailsService.ROLE_PREFIX.length())
                        : a)
                .toList();
    }
}
