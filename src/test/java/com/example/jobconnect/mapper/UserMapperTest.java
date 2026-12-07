package com.example.jobconnect.mapper;

import com.example.jobconnect.dto.request.UpdateProfileRequest;
import com.example.jobconnect.dto.response.UserProfileResponse;
import com.example.jobconnect.model.entity.Employer;
import com.example.jobconnect.model.entity.JobSeeker;
import com.example.jobconnect.model.entity.Role;
import com.example.jobconnect.model.entity.User;
import com.example.jobconnect.service.profile.EmployerProfileHandler;
import com.example.jobconnect.service.profile.JobSeekerProfileHandler;
import com.example.jobconnect.service.profile.ProfileMapping;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    private final UserMapper userMapper =
            new UserMapper(List.of(new JobSeekerProfileHandler(), new EmployerProfileHandler()));

    @Test
    void toProfileResponse_ShouldApplyAnyAdditionalProfileMapping() {
        // A mapping-only profile (e.g. a future admin profile): shown on /me,
        // but not a ProfileRegistration, so it can never be self-registered
        ProfileMapping extra = new ProfileMapping() {
            @Override
            public void writeProfile(User user, UserProfileResponse response) {
                response.setWebsite("from-extra-mapping");
            }

            @Override
            public void applyUpdate(User user, UpdateProfileRequest request) {
            }
        };

        UserProfileResponse r = new UserMapper(List.of(extra)).toProfileResponse(jobSeekerUser());

        assertEquals("from-extra-mapping", r.getWebsite());
    }

    private User employerUser() {
        User user = User.builder()
                .fullName("Ahmed Hassan").email("ahmed@example.com").username("ahmed")
                .password("hashed-secret")
                .build();
        user.getRoles().add(roleNamed("EMPLOYER"));
        user.setEmployer(Employer.builder()
                .companyName("Acme").companyDescription("HR tools").website("https://acme.com")
                .user(user).build());
        return user;
    }

    private User jobSeekerUser() {
        User user = User.builder()
                .fullName("Sara Ali").email("sara@example.com").username("sara")
                .build();
        user.getRoles().add(roleNamed("JOB_SEEKER"));
        user.setJobSeeker(JobSeeker.builder()
                .skills("Java").experienceLevel("JUNIOR").user(user).build());
        return user;
    }

    private Role roleNamed(String name) {
        Role role = new Role();
        role.setName(name);
        return role;
    }

    @Test
    void builder_initializesRolesToEmptySet() {
        User user = User.builder().username("x").build();

        assertNotNull(user.getRoles());
        assertTrue(user.getRoles().isEmpty());
        // must not throw now that roles is never null
        assertTrue(userMapper.toProfileResponse(user).getRoles().isEmpty());
    }

    @Test
    void toProfileResponse_mapsEmployerFields_AndLeavesJobSeekerFieldsNull() {
        UserProfileResponse r = userMapper.toProfileResponse(employerUser());

        assertEquals("Ahmed Hassan", r.getFullName());
        assertEquals("ahmed@example.com", r.getEmail());
        assertEquals("ahmed", r.getUsername());
        assertEquals(Set.of("EMPLOYER"), r.getRoles());
        assertEquals("Acme", r.getCompanyName());
        assertEquals("HR tools", r.getCompanyDescription());
        assertEquals("https://acme.com", r.getWebsite());
        assertNull(r.getSkills());
        assertNull(r.getExperienceLevel());
    }

    @Test
    void toProfileResponse_mapsJobSeekerFields_AndLeavesEmployerFieldsNull() {
        UserProfileResponse r = userMapper.toProfileResponse(jobSeekerUser());

        assertEquals(Set.of("JOB_SEEKER"), r.getRoles());
        assertEquals("Java", r.getSkills());
        assertEquals("JUNIOR", r.getExperienceLevel());
        assertNull(r.getCompanyName());
        assertNull(r.getCompanyDescription());
        assertNull(r.getWebsite());
    }

    @Test
    void applyUpdate_changesOnlyNonNullFields_ForEmployer() {
        User user = employerUser();
        UpdateProfileRequest req = new UpdateProfileRequest();
        req.setFullName("Ahmed H.");
        req.setCompanyName("Acme Inc");
        req.setSkills("ignored for employers");

        userMapper.applyUpdate(user, req);

        assertEquals("Ahmed H.", user.getFullName());
        assertEquals("ahmed@example.com", user.getEmail());
        assertEquals("Acme Inc", user.getEmployer().getCompanyName());
        assertEquals("HR tools", user.getEmployer().getCompanyDescription());
        assertNull(user.getJobSeeker());
    }

    @Test
    void applyUpdate_changesOnlyNonNullFields_ForJobSeeker() {
        User user = jobSeekerUser();
        UpdateProfileRequest req = new UpdateProfileRequest();
        req.setExperienceLevel("MID");
        req.setCompanyName("ignored for job seekers");

        userMapper.applyUpdate(user, req);

        assertEquals("MID", user.getJobSeeker().getExperienceLevel());
        assertEquals("Java", user.getJobSeeker().getSkills());
        assertEquals("Sara Ali", user.getFullName());
        assertNull(user.getEmployer());
    }
}
