package com.example.jobconnect.mapper;

import com.example.jobconnect.dto.request.UpdateProfileRequest;
import com.example.jobconnect.dto.response.UserProfileResponse;
import com.example.jobconnect.model.entity.Role;
import com.example.jobconnect.model.entity.User;
import com.example.jobconnect.service.profile.RoleProfileHandler;
import com.example.jobconnect.service.profile.RoleProfileHandlers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Maps {@link User} to and from the profile DTOs.
 * Handles the common user fields; each {@link RoleProfileHandler} maps its own
 * profile's fields, so a new profile type does not change this class.
 */
@Component
@RequiredArgsConstructor
public class UserMapper {

    private final RoleProfileHandlers profileHandlers;

    public UserProfileResponse toProfileResponse(User user) {
        UserProfileResponse response = UserProfileResponse.builder()
                .fullName(user.getFullName())
                .email(user.getEmail())
                .username(user.getUsername())
                .roles(user.getRoles().stream()
                        .map(Role::getName)
                        .collect(Collectors.toSet()))
                .build();

        profileHandlers.all().forEach(handler -> handler.writeProfile(user, response));

        return response;
    }

    /**
     * Partial update: copies only the fields that were sent (non-null) onto the user.
     * Profile fields only apply to users that have that profile.
     */
    public void applyUpdate(User user, UpdateProfileRequest request) {
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }

        profileHandlers.all().forEach(handler -> handler.applyUpdate(user, request));
    }
}
