package com.example.jobconnect.service.profile;

import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Registry of all {@link ProfileRegistration} beans, keyed by role name.
 * These are exactly the roles allowed at public registration.
 * Spring injects every registration, so adding a role never requires editing this class.
 */
@Component
public class ProfileRegistrations {

    private final Map<String, ProfileRegistration> byRole = new TreeMap<>();

    public ProfileRegistrations(Collection<ProfileRegistration> registrations) {
        for (ProfileRegistration registration : registrations) {
            ProfileRegistration previous = byRole.put(registration.role(), registration);
            if (previous != null) {
                throw new IllegalStateException("Two profile registrations for role " + registration.role());
            }
        }
    }

    /** The registration for a role, or empty if the role cannot be chosen at registration. */
    public Optional<ProfileRegistration> forRole(String role) {
        return Optional.ofNullable(role).map(byRole::get);
    }

    /** Self-registerable role names, sorted, e.g. [EMPLOYER, JOB_SEEKER]. */
    public List<String> roles() {
        return List.copyOf(byRole.keySet());
    }

    /** Self-registerable role names, sorted, e.g. "EMPLOYER, JOB_SEEKER". */
    public String roleNames() {
        return String.join(", ", roles());
    }
}
