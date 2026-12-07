package com.example.jobconnect.service.profile;

import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Registry of all {@link RoleProfileHandler} beans, keyed by role name.
 * Spring injects every handler, so adding a role never requires editing this class.
 */
@Component
public class RoleProfileHandlers {

    private final Map<String, RoleProfileHandler> byRole = new TreeMap<>();

    public RoleProfileHandlers(Collection<RoleProfileHandler> handlers) {
        for (RoleProfileHandler handler : handlers) {
            RoleProfileHandler previous = byRole.put(handler.role(), handler);
            if (previous != null) {
                throw new IllegalStateException("Two profile handlers for role " + handler.role());
            }
        }
    }

    /** The handler for a role, or empty if the role cannot be chosen at registration. */
    public Optional<RoleProfileHandler> forRole(String role) {
        return Optional.ofNullable(role).map(byRole::get);
    }

    public Collection<RoleProfileHandler> all() {
        return byRole.values();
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
