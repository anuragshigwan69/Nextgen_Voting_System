package com.nextgen.voting.service;

import com.nextgen.voting.dto.AuthDtos.*;
import com.nextgen.voting.entity.Admin;
import com.nextgen.voting.entity.OtpPurpose;
import com.nextgen.voting.entity.Student;
import com.nextgen.voting.exception.ApiException;
import com.nextgen.voting.repository.AdminRepository;
import com.nextgen.voting.repository.StudentRepository;
import com.nextgen.voting.security.AuthUser;
import com.nextgen.voting.security.JwtService;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Registration, two-step login (password + email OTP) and password reset. */
@Service
public class AuthService {

    private final StudentRepository studentRepository;
    private final AdminRepository adminRepository;
    private final OtpService otpService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(StudentRepository studentRepository, AdminRepository adminRepository, OtpService otpService,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.studentRepository = studentRepository;
        this.adminRepository = adminRepository;
        this.otpService = otpService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /** Step 1 of registration: save the student as unverified and email an OTP. */
    @Transactional
    public OtpSentResponse register(RegisterRequest req) {
        String email = normalizeEmail(req.email());
        String zprn = req.zprn().trim();

        Student existing = studentRepository.findByEmailIgnoreCase(email).orElse(null);
        if (existing != null && existing.isVerified()) {
            throw ApiException.conflict("An account with this email already exists. Please log in.");
        }
        studentRepository.findByZprn(zprn).ifPresent(other -> {
            if (existing == null || !other.getId().equals(existing.getId())) {
                throw ApiException.conflict("This ZPRN is already registered.");
            }
        });

        Student s = existing != null ? existing : new Student();   // re-registering an unverified account updates it
        s.setName(req.name().trim());
        s.setZprn(zprn);
        s.setEmail(email);
        s.setClassName(req.className().trim());
        s.setDivision(req.division().trim().toUpperCase(Locale.ROOT));
        s.setPasswordHash(passwordEncoder.encode(req.password()));
        s.setVerified(false);
        studentRepository.save(s);

        otpService.issue(email, OtpPurpose.REGISTER);
        return new OtpSentResponse("OTP sent. Check your email to finish registering.", maskEmail(email));
    }

    /** Step 2 of registration: confirm the emailed OTP. */
    @Transactional
    public MessageResponse verifyRegistration(VerifyEmailRequest req) {
        String email = normalizeEmail(req.email());
        Student student = studentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> ApiException.notFound("No registration found for this email."));
        if (student.isVerified()) {
            return new MessageResponse("Email already verified. You can log in.");
        }
        otpService.verify(email, OtpPurpose.REGISTER, req.otp());
        student.setVerified(true);
        return new MessageResponse("Email verified. You can now log in.");
    }

    /** Step 1 of login: check ZPRN and password, then email an OTP. */
    @Transactional
    public OtpSentResponse login(LoginRequest req) {
        Student student = studentRepository.findByZprn(req.zprn().trim())
                .filter(s -> passwordEncoder.matches(req.password(), s.getPasswordHash()))
                .orElseThrow(() -> ApiException.unauthorized("Incorrect ZPRN or password."));
        if (!student.isVerified()) {
            throw ApiException.forbidden("Please verify your email before logging in.");
        }
        otpService.issue(student.getEmail(), OtpPurpose.LOGIN);
        return new OtpSentResponse("OTP sent to your email.", maskEmail(student.getEmail()));
    }

    /** Step 2 of login: confirm the OTP and return a JWT. */
    @Transactional
    public AuthResponse verifyLogin(LoginOtpRequest req) {
        Student student = studentRepository.findByZprn(req.zprn().trim())
                .orElseThrow(() -> ApiException.unauthorized("Incorrect ZPRN."));
        otpService.verify(student.getEmail(), OtpPurpose.LOGIN, req.otp());
        AuthUser user = new AuthUser(student.getId(), AuthUser.STUDENT, student.getName());
        return new AuthResponse(jwtService.createToken(user), user.role(), user.name());
    }

    /** Always answers the same way, so nobody can use it to find out which emails are registered. */
    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest req) {
        String email = normalizeEmail(req.email());
        studentRepository.findByEmailIgnoreCase(email)
                .ifPresent(s -> otpService.issue(s.getEmail(), OtpPurpose.RESET_PASSWORD));
        return new MessageResponse("If this email is registered, an OTP has been sent to it.");
    }

    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest req) {
        String email = normalizeEmail(req.email());
        Student student = studentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> ApiException.badRequest("Incorrect OTP."));
        otpService.verify(email, OtpPurpose.RESET_PASSWORD, req.otp());
        student.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        student.setVerified(true);   // receiving the OTP proves they own the email
        return new MessageResponse("Password changed. You can now log in.");
    }

    @Transactional(readOnly = true)
    public AuthResponse adminLogin(AdminLoginRequest req) {
        Admin admin = adminRepository.findByUsername(req.username().trim())
                .filter(a -> passwordEncoder.matches(req.password(), a.getPasswordHash()))
                .orElseThrow(() -> ApiException.unauthorized("Incorrect username or password."));
        AuthUser user = new AuthUser(admin.getId(), AuthUser.ADMIN, admin.getUsername());
        return new AuthResponse(jwtService.createToken(user), user.role(), user.name());
    }

    static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /** "student@college.edu" becomes "st****@college.edu". */
    static String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 2) {
            return "****" + email.substring(Math.max(at, 0));
        }
        return email.substring(0, 2) + "****" + email.substring(at);
    }
}
