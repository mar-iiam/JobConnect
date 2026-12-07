package com.example.jobconnect.service.profile;

import com.example.jobconnect.dto.request.RegisterRequest;
import com.example.jobconnect.dto.request.UpdateProfileRequest;
import com.example.jobconnect.dto.response.UserProfileResponse;
import com.example.jobconnect.exception.ApiException;
import com.example.jobconnect.model.entity.Employer;
import com.example.jobconnect.model.entity.User;
import org.springframework.stereotype.Component;

@Component
public class EmployerProfileHandler implements ProfileRegistration, ProfileMapping {

    @Override
    public String role() {
        return "EMPLOYER";
    }

    @Override
    public void validateRegistration(RegisterRequest request) {
        if (request.getCompanyName() == null) {
            throw new ApiException(400, "Company name is required", "USER_004");
        }
    }

    @Override
    public void createProfile(User user, RegisterRequest request) {
        user.setEmployer(Employer.builder()
                .companyName(request.getCompanyName())
                .companyDescription(request.getCompanyDescription())
                .website(request.getWebsite())
                .user(user)
                .build());
    }

    @Override
    public void writeProfile(User user, UserProfileResponse response) {
        Employer employer = user.getEmployer();
        if (employer == null) {
            return;
        }
        response.setCompanyName(employer.getCompanyName());
        response.setCompanyDescription(employer.getCompanyDescription());
        response.setWebsite(employer.getWebsite());
    }

    @Override
    public void applyUpdate(User user, UpdateProfileRequest request) {
        Employer employer = user.getEmployer();
        if (employer == null) {
            return;
        }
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
