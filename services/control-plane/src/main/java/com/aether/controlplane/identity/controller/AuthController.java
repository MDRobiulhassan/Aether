package com.aether.controlplane.identity.controller;

import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.dto.request.auth.LoginRequest;
import com.aether.controlplane.identity.dto.request.auth.SignupRequest;
import com.aether.controlplane.identity.dto.request.emailverify.EmailRequest;
import com.aether.controlplane.identity.dto.request.emailverify.VerifyEmailRequest;
import com.aether.controlplane.identity.dto.request.passwordreset.ResetPasswordRequest;
import com.aether.controlplane.identity.dto.request.passwordreset.VerifyOtpRequest;
import com.aether.controlplane.identity.ratelimit.AuthRateLimiter;
import com.aether.controlplane.identity.security.AuthenticationCookieWriter;
import com.aether.controlplane.identity.security.CookieUtil;
import com.aether.controlplane.identity.service.AuthService;
import com.aether.controlplane.identity.service.EmailVerificationService;
import com.aether.controlplane.identity.service.PasswordService;
import com.aether.controlplane.identity.service.SessionService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SessionService sessionService;
    private final EmailVerificationService emailVerificationService;
    private final PasswordService passwordService;
    private final AuthenticationCookieWriter authenticationCookieWriter;
    private final AuthRateLimiter authRateLimiter;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest request) {
        authRateLimiter.enforceOtpSendLimit(request.email());
        authService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request,
                                   HttpServletResponse response) {
        authRateLimiter.enforceLoginLimit(request.email());
        AuthTokensDTO tokens = authService.login(request);
        authenticationCookieWriter.addAuthCookies(response, tokens.accessToken(), tokens.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
        @Parameter(hidden = true)
        @CookieValue(name = CookieUtil.REFRESH_COOKIE, required = false) String refreshToken,
        HttpServletResponse response) {
        AuthTokensDTO tokens = sessionService.refresh(refreshToken);
        authenticationCookieWriter.addAuthCookies(response, tokens.accessToken(), tokens.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
        @Parameter(hidden = true)
        @CookieValue(name = CookieUtil.REFRESH_COOKIE, required = false) String refreshToken,
        HttpServletResponse response) {
        sessionService.endSession(refreshToken);
        authenticationCookieWriter.clearAuthCookies(response);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        authRateLimiter.enforceOtpVerifyLimit(request.email());
        return ResponseEntity.ok(emailVerificationService.verifyEmail(request));
    }

    @PostMapping("/verify-email/resend")
    public ResponseEntity<?> resendVerificationEmail(@Valid @RequestBody EmailRequest request) {
        authRateLimiter.enforceOtpSendLimit(request.email());
        emailVerificationService.resendVerificationEmail(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody EmailRequest request) {
        authRateLimiter.enforceOtpSendLimit(request.email());
        passwordService.requestReset(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        authRateLimiter.enforceOtpVerifyLimit(request.email());
        return ResponseEntity.ok(passwordService.verifyOtp(request));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordService.resetPassword(request);
        return ResponseEntity.noContent().build();
    }
}
