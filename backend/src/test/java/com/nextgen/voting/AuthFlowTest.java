package com.nextgen.voting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nextgen.voting.entity.OtpPurpose;
import com.nextgen.voting.support.IntegrationTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AuthFlowTest extends IntegrationTestBase {

    private static final String ZPRN = "ZPRN1001";
    private static final String EMAIL = "student@example.com";

    @Test
    @DisplayName("Register, verify email, then log in with password + OTP to get a student token")
    void fullRegistrationAndLogin() throws Exception {
        register(ZPRN, EMAIL)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maskedEmail").value("st****@example.com"));

        postJson("/api/auth/register/verify", """
                {"email": "%s", "otp": "%s"}
                """.formatted(EMAIL, otpSender.lastCode(EMAIL, OtpPurpose.REGISTER)))
                .andExpect(status().isOk());

        String token = loginWithOtp(ZPRN, EMAIL, STUDENT_PASSWORD);

        mvc.perform(withToken(get("/api/student/me"), token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.zprn").value(ZPRN))
                .andExpect(jsonPath("$.division").value("A"))
                .andExpect(jsonPath("$.votedPositionIds").isEmpty());
    }

    @Test
    void passwordIsStoredAsBcryptHashNotPlainText() throws Exception {
        registerAndVerify(ZPRN, EMAIL);
        String hash = studentRepository.findByZprn(ZPRN).orElseThrow().getPasswordHash();
        assertThat(hash).isNotEqualTo(STUDENT_PASSWORD).startsWith("$2");
    }

    @Test
    void loginIsRefusedUntilEmailIsVerified() throws Exception {
        register(ZPRN, EMAIL).andExpect(status().isOk());
        postJson("/api/auth/login", """
                {"zprn": "%s", "password": "%s"}
                """.formatted(ZPRN, STUDENT_PASSWORD))
                .andExpect(status().isForbidden());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        registerAndVerify(ZPRN, EMAIL);
        postJson("/api/auth/login", """
                {"zprn": "%s", "password": "wrong-password"}
                """.formatted(ZPRN))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sameZprnCannotRegisterTwice() throws Exception {
        registerAndVerify(ZPRN, EMAIL);
        register(ZPRN, "other@example.com").andExpect(status().isConflict());
    }

    @Test
    void otpWorksOnlyOnce() throws Exception {
        registerAndVerify(ZPRN, EMAIL);
        postJson("/api/auth/login", """
                {"zprn": "%s", "password": "%s"}
                """.formatted(ZPRN, STUDENT_PASSWORD)).andExpect(status().isOk());
        String otp = otpSender.lastCode(EMAIL, OtpPurpose.LOGIN);
        String body = """
                {"zprn": "%s", "otp": "%s"}
                """.formatted(ZPRN, otp);

        postJson("/api/auth/login/verify", body).andExpect(status().isOk());
        postJson("/api/auth/login/verify", body).andExpect(status().isBadRequest());
    }

    @Test
    void otpIsLockedAfterFiveWrongAttempts() throws Exception {
        register(ZPRN, EMAIL).andExpect(status().isOk());
        String correct = otpSender.lastCode(EMAIL, OtpPurpose.REGISTER);
        String wrong = correct.equals("000000") ? "111111" : "000000";

        for (int i = 0; i < 5; i++) {
            postJson("/api/auth/register/verify", """
                    {"email": "%s", "otp": "%s"}
                    """.formatted(EMAIL, wrong))
                    .andExpect(status().isBadRequest());
        }
        // Even the correct code is refused now.
        postJson("/api/auth/register/verify", """
                {"email": "%s", "otp": "%s"}
                """.formatted(EMAIL, correct))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void forgotPasswordThenResetLetsStudentLogInWithNewPassword() throws Exception {
        registerAndVerify(ZPRN, EMAIL);
        postJson("/api/auth/forgot-password", """
                {"email": "%s"}
                """.formatted(EMAIL)).andExpect(status().isOk());

        postJson("/api/auth/reset-password", """
                {"email": "%s", "otp": "%s", "newPassword": "BrandNew@456"}
                """.formatted(EMAIL, otpSender.lastCode(EMAIL, OtpPurpose.RESET_PASSWORD)))
                .andExpect(status().isOk());

        postJson("/api/auth/login", """
                {"zprn": "%s", "password": "%s"}
                """.formatted(ZPRN, STUDENT_PASSWORD)).andExpect(status().isUnauthorized());
        assertThat(loginWithOtp(ZPRN, EMAIL, "BrandNew@456")).isNotBlank();
    }

    @Test
    void forgotPasswordDoesNotRevealWhetherEmailExists() throws Exception {
        postJson("/api/auth/forgot-password", """
                {"email": "nobody@example.com"}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("If this email is registered, an OTP has been sent to it."));
    }

    @Test
    void invalidInputGetsAClearError() throws Exception {
        postJson("/api/auth/register", """
                {"name": "X", "zprn": "Z1", "email": "not-an-email",
                 "className": "TE", "division": "A", "password": "Secret@123"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.startsWith("email")));
    }

    @Test
    void adminLoginWithWrongPasswordIsRejected() throws Exception {
        postJson("/api/auth/admin/login", """
                {"username": "admin", "password": "nope"}
                """).andExpect(status().isUnauthorized());
    }
}
