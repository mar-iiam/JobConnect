package com.example.jobconnect.service.profile;

import com.example.jobconnect.dto.request.RegisterRequest;
import com.example.jobconnect.dto.request.UpdateProfileRequest;
import com.example.jobconnect.dto.response.UserProfileResponse;
import com.example.jobconnect.model.entity.User;

/**
 * Everything that differs per role-specific profile (job seeker, employer, ...).
 *
 * To support a new self-registerable role, add a new @Component implementing this
 * interface (and its row in the roles table). AuthService and UserMapper pick it up
 * automatically and do not need to change.
 *
 * Roles without a handler (e.g. ADMIN) cannot be chosen at public registration.
 */
public interface RoleProfileHandler {

    /** Role name exactly as stored in the roles table, e.g. "EMPLOYER". */
    String role();

    /** Throws ApiException (400) if role-specific registration fields are missing or invalid. */
    void validateRegistration(RegisterRequest request);

    /** Creates this role's profile and attaches it to the new user (saved by cascade). */
    void createProfile(User user, RegisterRequest request);

    /** Copies this profile's fields into the response; does nothing if the user has no such profile. */
    void writeProfile(User user, UserProfileResponse response);

    /** Partial update of this profile's fields; does nothing if the user has no such profile. */
    void applyUpdate(User user, UpdateProfileRequest request);
}
