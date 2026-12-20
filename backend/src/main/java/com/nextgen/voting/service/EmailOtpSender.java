package com.nextgen.voting.service;

import com.nextgen.voting.entity.OtpPurpose;
import com.nextgen.voting.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/** Sends OTPs by real email. Active when MAIL_ENABLED=true. */
@Component
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "true")
public class EmailOtpSender implements OtpSender {

    private final JavaMailSender mailSender;
    private final String from;
    private final long expiryMinutes;

    public EmailOtpSender(JavaMailSender mailSender,
                          @Value("${spring.mail.username}") String from,
                          @Value("${app.otp.expiry-minutes}") long expiryMinutes) {
        this.mailSender = mailSender;
        this.from = from;
        this.expiryMinutes = expiryMinutes;
    }

    @Override
    public void send(String email, OtpPurpose purpose, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject("Your NextGen Voting System OTP");
        message.setText("Your one-time password to " + purpose.label() + " is: " + code + "\n\n"
                + "It expires in " + expiryMinutes + " minutes. If you did not request it, ignore this email.");
        try {
            mailSender.send(message);
        } catch (MailException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Could not send the OTP email. Try again later.");
        }
    }
}
