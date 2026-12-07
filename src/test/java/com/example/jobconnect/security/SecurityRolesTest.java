package com.example.jobconnect.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SecurityRolesTest {

    @Test
    void toAuthority_ShouldAddPrefix() {
        assertEquals("ROLE_EMPLOYER", SecurityRoles.toAuthority("EMPLOYER"));
    }

    @Test
    void toRoleName_ShouldStripPrefix() {
        assertEquals("EMPLOYER", SecurityRoles.toRoleName("ROLE_EMPLOYER"));
    }

    @Test
    void toRoleName_ShouldLeaveUnprefixedAuthoritiesUnchanged() {
        assertEquals("SCOPE_read", SecurityRoles.toRoleName("SCOPE_read"));
    }

    @Test
    void roundTrip_ShouldReturnOriginalName() {
        assertEquals("JOB_SEEKER", SecurityRoles.toRoleName(SecurityRoles.toAuthority("JOB_SEEKER")));
    }
}
