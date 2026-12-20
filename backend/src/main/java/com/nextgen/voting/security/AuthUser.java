package com.nextgen.voting.security;

/** The logged-in user, read from the JWT. Controllers receive it with @AuthenticationPrincipal. */
public record AuthUser(Long id, String role, String name) {
    public static final String STUDENT = "STUDENT";
    public static final String ADMIN = "ADMIN";
}
