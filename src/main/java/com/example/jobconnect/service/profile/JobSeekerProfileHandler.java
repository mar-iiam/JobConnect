package com.example.jobconnect.service.profile;

import com.example.jobconnect.dto.request.RegisterRequest;
import com.example.jobconnect.dto.request.UpdateProfileRequest;
import com.example.jobconnect.dto.response.UserProfileResponse;
import com.example.jobconnect.exception.ApiException;
import com.example.jobconnect.model.entity.JobSeeker;
import com.example.jobconnect.model.entity.User;
import org.springframework.stereotype.Component;

@Component
public class JobSeekerProfileHandler implements ProfileRegistration, ProfileMapping {

    @Override
    public String role() {
        return "JOB_SEEKER";
    }

    @Override
    public void validateRegistration(RegisterRequest request) {
        if (request.getExperienceLevel() == null) {
            throw new ApiException(400, "Experience Level is required", "USER_003");
        }
    }

    @Override
    public void createProfile(User user, RegisterRequest request) {
        user.setJobSeeker(JobSeeker.builder()
                .skills(request.getSkills())
                .experienceLevel(request.getExperienceLevel())
                .user(user)
                .build());
    }

    @Override
    public void writeProfile(User user, UserProfileResponse response) {
        JobSeeker jobSeeker = user.getJobSeeker();
        if (jobSeeker == null) {
            return;
        }
        response.setSkills(jobSeeker.getSkills());
        response.setExperienceLevel(jobSeeker.getExperienceLevel());
    }

    @Override
    public void applyUpdate(User user, UpdateProfileRequest request) {
        JobSeeker jobSeeker = user.getJobSeeker();
        if (jobSeeker == null) {
            return;
        }
        if (request.getSkills() != null) {
            jobSeeker.setSkills(request.getSkills());
        }
        if (request.getExperienceLevel() != null) {
            jobSeeker.setExperienceLevel(request.getExperienceLevel());
        }
    }
}
