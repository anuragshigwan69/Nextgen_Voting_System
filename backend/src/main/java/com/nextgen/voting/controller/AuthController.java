package com.nextgen.voting.controller;

import com.nextgen.voting.dto.AuthDtos.*;
import com.nextgen.voting.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public OtpSentResponse register(@Valid @RequestBody RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/register/verify")
    public MessageResponse verifyRegistration(@Valid @RequestBody VerifyEmailRequest req) {
        return authService.verifyRegistration(req);
    }

    @PostMapping("/login")
    public OtpSentResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @PostMapping("/login/verify")
    public AuthResponse verifyLogin(@Valid @RequestBody LoginOtpRequest req) {
        return authService.verifyLogin(req);
    }

    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest req) {
        return authService.forgotPassword(req);
    }

    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest req) {
        return authService.resetPassword(req);
    }

    @PostMapping("/admin/login")
    public AuthResponse adminLogin(@Valid @RequestBody AdminLoginRequest req) {
        return authService.adminLogin(req);
    }
}
