package com.example.jobconnect.mapper;

import com.example.jobconnect.dto.request.UpdateProfileRequest;
import com.example.jobconnect.dto.response.UserProfileResponse;
import com.example.jobconnect.model.entity.Employer;
import com.example.jobconnect.model.entity.JobSeeker;
import com.example.jobconnect.model.entity.Role;
import com.example.jobconnect.model.entity.User;

import java.util.stream.Collectors;

/**
 * Converts {@link User} entities into the DTOs returned by the API.
 */
public final class UserMapper {

    private UserMapper() {
    }

    public static UserProfileResponse toProfileResponse(User user) {
        return UserProfileResponse.builder()
                .fullName(user.getFullName())
                .email(user.getEmail())
                .username(user.getUsername())
                .roles(
                        user.getRoles().stream()
                                .map(Role::getName)
                                .collect(Collectors.toSet())
                )
                .skills(user.getJobSeeker() != null ? user.getJobSeeker().getSkills() : null)
                .experienceLevel(user.getJobSeeker() != null ? user.getJobSeeker().getExperienceLevel() : null)
                .companyName(user.getEmployer() != null ? user.getEmployer().getCompanyName() : null)
                .companyDescription(user.getEmployer() != null ? user.getEmployer().getCompanyDescription() : null)
                .website(user.getEmployer() != null ? user.getEmployer().getWebsite() : null)
                .build();
    }

    /**
     * Partial update: copies only the fields that were sent (non-null) onto the user.
     * Job-seeker fields apply only to job seekers, employer fields only to employers.
     */
    public static void applyUpdate(User user, UpdateProfileRequest request) {
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }

        JobSeeker jobSeeker = user.getJobSeeker();
        if (jobSeeker != null) {
            if (request.getSkills() != null) {
                jobSeeker.setSkills(request.getSkills());
            }
            if (request.getExperienceLevel() != null) {
                jobSeeker.setExperienceLevel(request.getExperienceLevel());
            }
        }

        Employer employer = user.getEmployer();
        if (employer != null) {
            if (request.getCompanyName() != null) {
                employer.setCompanyName(request.getCompanyName());
            }
            if (request.getCompanyDescription() != null) {
                employer.setCompanyDescription(request.getCompanyDescription());
            }
            if (request.getWebsite() != null) {
                employer.setWebsite(request.getWebsite());
            }
        }
    }
}
