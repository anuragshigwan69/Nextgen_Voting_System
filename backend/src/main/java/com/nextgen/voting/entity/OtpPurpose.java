package com.nextgen.voting.entity;

public enum OtpPurpose {
    REGISTER("verify your email"),
    LOGIN("log in"),
    RESET_PASSWORD("reset your password");

    private final String label;

    OtpPurpose(String label) { this.label = label; }

    /** Human-readable text used in the OTP email, e.g. "log in". */
    public String label() { return label; }
}
