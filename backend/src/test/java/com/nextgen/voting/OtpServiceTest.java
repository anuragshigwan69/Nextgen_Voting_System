package com.nextgen.voting;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nextgen.voting.entity.OtpPurpose;
import com.nextgen.voting.entity.OtpToken;
import com.nextgen.voting.exception.ApiException;
import com.nextgen.voting.service.OtpService;
import com.nextgen.voting.support.IntegrationTestBase;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class OtpServiceTest extends IntegrationTestBase {

    private static final String EMAIL = "s1@example.com";

    @Autowired
    private OtpService otpService;

    @Test
    void expiredOtpIsRejected() {
        otpService.issue(EMAIL, OtpPurpose.LOGIN);
        String code = otpSender.lastCode(EMAIL, OtpPurpose.LOGIN);
        OtpToken token = otpTokenRepository.findAll().getFirst();
        token.setExpiresAt(Instant.now().minusSeconds(1));
        otpTokenRepository.save(token);

        assertThatThrownBy(() -> otpService.verify(EMAIL, OtpPurpose.LOGIN, code))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("expired");
    }

    @Test
    void requestingANewOtpCancelsTheOldOne() {
        otpService.issue(EMAIL, OtpPurpose.LOGIN);
        String oldCode = otpSender.lastCode(EMAIL, OtpPurpose.LOGIN);
        otpService.issue(EMAIL, OtpPurpose.LOGIN);
        String newCode = otpSender.lastCode(EMAIL, OtpPurpose.LOGIN);

        if (!oldCode.equals(newCode)) {
            assertThatThrownBy(() -> otpService.verify(EMAIL, OtpPurpose.LOGIN, oldCode))
                    .isInstanceOf(ApiException.class);
        }
        otpService.verify(EMAIL, OtpPurpose.LOGIN, newCode);
    }

    @Test
    void otpForOnePurposeCannotBeUsedForAnother() {
        otpService.issue(EMAIL, OtpPurpose.REGISTER);
        String code = otpSender.lastCode(EMAIL, OtpPurpose.REGISTER);

        assertThatThrownBy(() -> otpService.verify(EMAIL, OtpPurpose.RESET_PASSWORD, code))
                .isInstanceOf(ApiException.class);
    }
}
