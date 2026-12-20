package com.nextgen.voting.service;

import com.nextgen.voting.entity.OtpPurpose;

/** Delivers an OTP code to a student. */
public interface OtpSender {
    void send(String email, OtpPurpose purpose, String code);
}
