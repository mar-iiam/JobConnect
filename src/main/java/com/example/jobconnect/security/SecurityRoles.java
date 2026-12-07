package com.example.jobconnect.security;

/**
 * Converts between role names stored in the database ("EMPLOYER") and Spring
 * Security authorities ("ROLE_EMPLOYER"). hasRole("EMPLOYER") checks for the
 * prefixed authority, while clients and the DB use the plain name.
 */
public final class SecurityRoles {

    public static final String ROLE_PREFIX = "ROLE_";

    private SecurityRoles() {
    }

    /** "EMPLOYER" -> "ROLE_EMPLOYER" */
    public static String toAuthority(String roleName) {
        return ROLE_PREFIX + roleName;
    }

    /** "ROLE_EMPLOYER" -> "EMPLOYER"; values without the prefix are returned unchanged. */
    public static String toRoleName(String authority) {
        return authority.startsWith(ROLE_PREFIX)
                ? authority.substring(ROLE_PREFIX.length())
                : authority;
    }
}
