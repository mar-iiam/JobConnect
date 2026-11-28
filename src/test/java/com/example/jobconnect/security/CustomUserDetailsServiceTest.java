package com.example.jobconnect.security;

import com.example.jobconnect.model.entity.Role;
import com.example.jobconnect.model.entity.User;
import com.example.jobconnect.repository.jpa.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomUserDetailsServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final CustomUserDetailsService service = new CustomUserDetailsService(userRepository);

    @Test
    void loadsUser_WithRolePrefixedAuthorities() {
        Role role = new Role();
        role.setName("EMPLOYER");
        User user = User.builder().username("ahmed").password("hash").build();
        user.getRoles().add(role);
        when(userRepository.findByUsername("ahmed")).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("ahmed");

        assertEquals("ahmed", details.getUsername());
        assertEquals("hash", details.getPassword());
        assertEquals(java.util.Set.of("ROLE_EMPLOYER"),
                details.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .collect(Collectors.toSet()));
    }

    @Test
    void throws_WhenUserMissing() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("ghost"));
    }
}
