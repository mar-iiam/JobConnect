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
import com.example.jobconnect.security.TokenService;
import com.example.jobconnect.service.profile.EmployerProfileHandler;
import com.example.jobconnect.service.profile.JobSeekerProfileHandler;
import com.example.jobconnect.service.profile.ProfileRegistrations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String IP = "127.0.0.1";

    @Mock
    UserRepository userRepository;

    @Mock
    RoleRepository roleRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    AuthenticationManager authenticationManager;

    @Mock
    TokenService tokenService;

    @Mock
    ApplicationEventPublisher events;

    // Real registrations: the role rules are part of what is being tested
    @Spy
    ProfileRegistrations profileRegistrations = new ProfileRegistrations(
            List.of(new JobSeekerProfileHandler(), new EmployerProfileHandler()));

    @InjectMocks
    AuthService authService;

    RegisterRequest request;

    @BeforeEach
    void setUp() {
        request = new RegisterRequest();
        request.setFullName("Ahmed");
        request.setEmail("ahmed@test.com");
        request.setUsername("ahmed");
        request.setPassword("123456");
        request.setRole("JOB_SEEKER");
        request.setSkills("Java");
        request.setExperienceLevel("Junior");
    }

    private void stubNoDuplicatesAndRole(String roleName) {
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(request.getUsername())).thenReturn(false);
        when(roleRepository.findByName(roleName))
                .thenReturn(Optional.of(Role.builder().name(roleName).build()));
    }

    // ---------- register ----------

    @Test
    void register_JobSeeker_ShouldSaveUserWithProfile_AndPublishEvent() {
        stubNoDuplicatesAndRole("JOB_SEEKER");
        when(passwordEncoder.encode("123456")).thenReturn("encodedPassword");

        authService.register(request, IP);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertEquals("encodedPassword", saved.getPassword());
        assertEquals("Junior", saved.getJobSeeker().getExperienceLevel());
        assertNull(saved.getEmployer());

        // id is null here because the mocked repository doesn't assign one
        verify(events).publishEvent(new UserRegisteredEvent(null, "ahmed", "ahmed@test.com", IP));
    }

    @Test
    void register_Employer_ShouldSaveUserWithEmployerProfile() {
        request.setRole("EMPLOYER");
        request.setCompanyName("Acme");
        stubNoDuplicatesAndRole("EMPLOYER");

        authService.register(request, IP);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("Acme", captor.getValue().getEmployer().getCompanyName());
        assertNull(captor.getValue().getJobSeeker());
    }

    @Test
    void register_ShouldRejectAdmin_WithoutTouchingDatabase() {
        request.setRole("ADMIN");

        ApiException exception = assertThrows(ApiException.class,
                () -> authService.register(request, IP));

        assertEquals(400, exception.getStatusCode());
        assertEquals("ROLE_001", exception.getErrorCode());
        assertEquals("Role must be one of: EMPLOYER, JOB_SEEKER", exception.getMessage());
        verifyNoInteractions(userRepository, roleRepository, passwordEncoder, events);
    }

    @Test
    void register_ShouldRejectUnknownRole() {
        request.setRole("SUPERUSER");

        ApiException exception = assertThrows(ApiException.class,
                () -> authService.register(request, IP));

        assertEquals("ROLE_001", exception.getErrorCode());
        verifyNoInteractions(userRepository);
    }

    @Test
    void register_ShouldThrowException_WhenEmailExists() {
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        ApiException exception = assertThrows(ApiException.class,
                () -> authService.register(request, IP));

        assertEquals("Email already exists", exception.getMessage());
        verify(userRepository, never()).save(any());
        verifyNoInteractions(events);
    }

    @Test
    void register_ShouldThrowException_WhenUsernameExists() {
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(request.getUsername())).thenReturn(true);

        ApiException exception = assertThrows(ApiException.class,
                () -> authService.register(request, IP));

        assertEquals("Username already exists", exception.getMessage());
    }

    @Test
    void register_ShouldFailAsServerError_WhenRoleRowMissing() {
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(request.getUsername())).thenReturn(false);
        when(roleRepository.findByName("JOB_SEEKER")).thenReturn(Optional.empty());

        // IllegalStateException is not a client error -> GlobalExceptionHandler returns 500
        assertThrows(IllegalStateException.class, () -> authService.register(request, IP));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_ShouldRejectJobSeekerWithoutExperienceLevel_BeforeTouchingDatabase() {
        request.setExperienceLevel(null);

        ApiException exception = assertThrows(ApiException.class,
                () -> authService.register(request, IP));

        assertEquals("USER_003", exception.getErrorCode());
        verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    void register_ShouldRejectEmployerWithoutCompanyName() {
        request.setRole("EMPLOYER");
        request.setCompanyName(null);

        ApiException exception = assertThrows(ApiException.class,
                () -> authService.register(request, IP));

        assertEquals("USER_004", exception.getErrorCode());
        verifyNoInteractions(userRepository);
    }

    // ---------- login ----------

    @Test
    void login_ShouldReturnTokenWithPlainRoleNames_AndPublishEvent() {
        var authentication = new UsernamePasswordAuthenticationToken(
                "ahmed", null, List.of(new SimpleGrantedAuthority("ROLE_EMPLOYER")));

        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(tokenService.generateToken("ahmed", List.of("EMPLOYER"))).thenReturn("jwt-token");

        JwtResponse response = authService.login(new LoginRequest("ahmed", "123456"), IP);

        assertEquals("jwt-token", response.token());
        verify(events).publishEvent(new UserLoggedInEvent("ahmed", IP));
    }

    @Test
    void login_ShouldNotIssueTokenOrPublish_WhenCredentialsAreWrong() {
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("bad"));

        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest("ahmed", "wrong"), IP));

        verify(tokenService, never()).generateToken(anyString(), any());
        verifyNoInteractions(events);
    }
}
