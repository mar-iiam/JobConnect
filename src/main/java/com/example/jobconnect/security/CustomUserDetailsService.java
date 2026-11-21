package com.example.jobconnect.security;


import com.example.jobconnect.model.entity.User;
import com.example.jobconnect.repository.jpa.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    public static final String ROLE_PREFIX = "ROLE_";

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        // Spring's hasRole("EMPLOYER") checks for the authority "ROLE_EMPLOYER",
        // so add the prefix here (DB role names stay plain: EMPLOYER, JOB_SEEKER, ADMIN)
        var authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(ROLE_PREFIX + role.getName()))
                .toList();

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                authorities
        );
    }
}
