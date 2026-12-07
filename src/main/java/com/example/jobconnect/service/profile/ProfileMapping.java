package com.example.jobconnect.service.profile;

import com.example.jobconnect.dto.request.UpdateProfileRequest;
import com.example.jobconnect.dto.response.UserProfileResponse;
import com.example.jobconnect.model.entity.User;

/**
 * Reads and updates one kind of role-specific profile (job seeker, employer, ...).
 * Used only by UserMapper; every implementation is applied to every user and
 * must do nothing when the user has no such profile.
 *
 * To support a new profile type, add a @Component implementing this interface;
 * UserMapper does not change.
 */
public interface ProfileMapping {

    /** Copies this profile's fields into the response; does nothing if the user has no such profile. */
    void writeProfile(User user, UserProfileResponse response);

    /** Partial update of this profile's fields; does nothing if the user has no such profile. */
    void applyUpdate(User user, UpdateProfileRequest request);
}
