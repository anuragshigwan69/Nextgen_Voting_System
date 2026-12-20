package com.nextgen.voting.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Request and response bodies for /api/auth. */
public final class AuthDtos {

    private AuthDtos() { }

    private static final String OTP_REGEX = "\\d{6}";
    private static final String OTP_MESSAGE = "must be a 6-digit code";

    public record RegisterRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(max = 30) String zprn,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(max = 30) String className,
            @NotBlank @Size(max = 10) String division,
            @NotBlank @Size(min = 8, max = 72) String password) { }

    public record VerifyEmailRequest(
            @NotBlank @Email String email,
            @NotBlank @Pattern(regexp = OTP_REGEX, message = OTP_MESSAGE) String otp) { }

    public record LoginRequest(@NotBlank String zprn, @NotBlank String password) { }

    public record LoginOtpRequest(
            @NotBlank String zprn,
            @NotBlank @Pattern(regexp = OTP_REGEX, message = OTP_MESSAGE) String otp) { }

    public record ForgotPasswordRequest(@NotBlank @Email String email) { }

    public record ResetPasswordRequest(
            @NotBlank @Email String email,
            @NotBlank @Pattern(regexp = OTP_REGEX, message = OTP_MESSAGE) String otp,
            @NotBlank @Size(min = 8, max = 72) String newPassword) { }

    public record AdminLoginRequest(@NotBlank String username, @NotBlank String password) { }

    public record AuthResponse(String token, String role, String name) { }

    public record OtpSentResponse(String message, String maskedEmail) { }

    public record MessageResponse(String message) { }
}
