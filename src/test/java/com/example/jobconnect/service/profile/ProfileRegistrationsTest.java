package com.example.jobconnect.service.profile;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProfileRegistrationsTest {

    private final ProfileRegistrations handlers = new ProfileRegistrations(
            List.of(new JobSeekerProfileHandler(), new EmployerProfileHandler()));

    @Test
    void forRole_ShouldFindRegisteredRoles() {
        assertInstanceOf(JobSeekerProfileHandler.class, handlers.forRole("JOB_SEEKER").orElseThrow());
        assertInstanceOf(EmployerProfileHandler.class, handlers.forRole("EMPLOYER").orElseThrow());
    }

    @Test
    void forRole_ShouldNotFindAdmin_SoAdminCannotSelfRegister() {
        assertTrue(handlers.forRole("ADMIN").isEmpty());
    }

    @Test
    void forRole_ShouldHandleNullAndUnknownRoles() {
        assertTrue(handlers.forRole(null).isEmpty());
        assertTrue(handlers.forRole("job_seeker").isEmpty()); // role names are exact
    }

    @Test
    void roleNames_ShouldBeSorted() {
        assertEquals("EMPLOYER, JOB_SEEKER", handlers.roleNames());
    }

    @Test
    void constructor_ShouldRejectTwoRegistrationsForSameRole() {
        assertThrows(IllegalStateException.class, () -> new ProfileRegistrations(
                List.of(new EmployerProfileHandler(), new EmployerProfileHandler())));
    }
}
