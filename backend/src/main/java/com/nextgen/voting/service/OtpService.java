package com.nextgen.voting.service;

import com.nextgen.voting.entity.OtpPurpose;
import com.nextgen.voting.entity.OtpToken;
import com.nextgen.voting.exception.ApiException;
import com.nextgen.voting.repository.OtpTokenRepository;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Creates, sends and checks one-time passwords. */
@Service
public class OtpService {

    private final OtpTokenRepository otpRepository;
    private final OtpSender otpSender;
    private final PasswordEncoder passwordEncoder;
    private final Duration expiry;
    private final int maxAttempts;
    private final SecureRandom random = new SecureRandom();

    public OtpService(OtpTokenRepository otpRepository, OtpSender otpSender, PasswordEncoder passwordEncoder,
                      @Value("${app.otp.expiry-minutes}") long expiryMinutes,
                      @Value("${app.otp.max-attempts}") int maxAttempts) {
        this.otpRepository = otpRepository;
        this.otpSender = otpSender;
        this.passwordEncoder = passwordEncoder;
        this.expiry = Duration.ofMinutes(expiryMinutes);
        this.maxAttempts = maxAttempts;
    }

    /** Replaces any earlier OTP for this email and purpose, then sends a new 6-digit code. */
    @Transactional
    public void issue(String email, OtpPurpose purpose) {
        otpRepository.deleteAllFor(email, purpose);
        String code = String.format("%06d", random.nextInt(1_000_000));
        otpRepository.save(new OtpToken(email, purpose, passwordEncoder.encode(code), Instant.now().plus(expiry)));
        otpSender.send(email, purpose, code);
    }

    /**
     * Throws ApiException unless the code is correct, unused and not expired.
     * Runs in its own transaction so a failed attempt is still counted when the caller rolls back.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, noRollbackFor = ApiException.class)
    public void verify(String email, OtpPurpose purpose, String code) {
        OtpToken token = otpRepository.findFirstByEmailIgnoreCaseAndPurposeAndUsedFalseOrderByIdDesc(email, purpose)
                .orElseThrow(() -> ApiException.badRequest("No OTP was requested, or it was already used. Request a new one."));
        if (token.isExpired()) {
            throw ApiException.badRequest("This OTP has expired. Request a new one.");
        }
        if (token.getAttempts() >= maxAttempts) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many wrong attempts. Request a new OTP.");
        }
        if (!passwordEncoder.matches(code, token.getCodeHash())) {
            token.recordFailedAttempt();
            throw ApiException.badRequest("Incorrect OTP.");
        }
        token.markUsed();
    }
}
