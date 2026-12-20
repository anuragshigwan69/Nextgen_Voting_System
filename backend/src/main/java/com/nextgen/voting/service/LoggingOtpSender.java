package com.nextgen.voting.service;

import com.nextgen.voting.entity.OtpPurpose;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Development fallback: prints the OTP in the server log instead of emailing it.
 * Active when MAIL_ENABLED is not "true", so you can run the app without a Gmail account.
 */
@Component
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "false", matchIfMissing = true)
public class LoggingOtpSender implements OtpSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingOtpSender.class);

    @Override
    public void send(String email, OtpPurpose purpose, String code) {
        log.warn("[DEV MODE - email disabled] OTP to {} for {}: {}", email, purpose.label(), code);
    }
}
