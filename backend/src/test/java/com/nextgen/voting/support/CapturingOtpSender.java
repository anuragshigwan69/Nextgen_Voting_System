package com.nextgen.voting.support;

import com.nextgen.voting.entity.OtpPurpose;
import com.nextgen.voting.service.OtpSender;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Test double: instead of emailing OTPs, remembers the last code sent to each email and purpose. */
public class CapturingOtpSender implements OtpSender {

    private final Map<String, String> lastCodes = new ConcurrentHashMap<>();

    @Override
    public void send(String email, OtpPurpose purpose, String code) {
        lastCodes.put(key(email, purpose), code);
    }

    public String lastCode(String email, OtpPurpose purpose) {
        String code = lastCodes.get(key(email, purpose));
        if (code == null) {
            throw new AssertionError("No OTP was sent to " + email + " for " + purpose);
        }
        return code;
    }

    public void clear() {
        lastCodes.clear();
    }

    private static String key(String email, OtpPurpose purpose) {
        return email.toLowerCase() + "|" + purpose;
    }
}
