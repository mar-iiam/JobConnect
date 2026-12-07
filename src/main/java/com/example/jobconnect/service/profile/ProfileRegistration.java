package com.example.jobconnect.service.profile;

import com.example.jobconnect.dto.request.RegisterRequest;
import com.example.jobconnect.model.entity.User;

/**
 * A role that users may pick themselves at public registration, plus how its
 * profile is validated and created. Used only by AuthService.
 *
 * Implementing this interface is what makes a role self-registerable, so it is
 * kept separate from {@link ProfileMapping}: a role can have a visible profile
 * (e.g. a future ADMIN profile) without becoming self-registerable.
 *
 * To add a self-registerable role, add a @Component implementing this interface
 * (and its row in the roles table); AuthService does not change.
 */
public interface ProfileRegistration {

    /** Role name exactly as stored in the roles table, e.g. "EMPLOYER". */
    String role();

    /** Throws ApiException (400) if role-specific registration fields are missing or invalid. */
    void validateRegistration(RegisterRequest request);

    /** Creates this role's profile and attaches it to the new user (saved by cascade). */
    void createProfile(User user, RegisterRequest request);
}
