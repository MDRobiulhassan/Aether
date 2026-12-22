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
import com.aether.controlplane.identity.service.PasswordResetService;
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
    private final PasswordResetService passwordResetService;
    private final AuthenticationCookieWriter cookieWriter;
    private final AuthRateLimiter rateLimiter;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest request) {
        rateLimiter.otpSend(request.email());
        authService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request,
                                   HttpServletResponse response) {
        rateLimiter.login(request.email());
        AuthTokensDTO tokens = authService.login(request);
        cookieWriter.addAuthCookies(response, tokens.accessToken(), tokens.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
        @Parameter(hidden = true)
        @CookieValue(name = CookieUtil.REFRESH_COOKIE, required = false) String refreshToken,
        HttpServletResponse response) {
        AuthTokensDTO tokens = sessionService.refresh(refreshToken);
        cookieWriter.addAuthCookies(response, tokens.accessToken(), tokens.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
        @Parameter(hidden = true)
        @CookieValue(name = CookieUtil.REFRESH_COOKIE, required = false) String refreshToken,
        HttpServletResponse response) {
        sessionService.endSession(refreshToken);
        cookieWriter.clearAuthCookies(response);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        rateLimiter.otpVerify(request.email());
        emailVerificationService.verify(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/verify-email/resend")
    public ResponseEntity<?> resendVerification(@Valid @RequestBody EmailRequest request) {
        rateLimiter.otpSend(request.email());
        emailVerificationService.resend(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody EmailRequest request) {
        rateLimiter.otpSend(request.email());
        passwordResetService.requestResetPassword(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        rateLimiter.otpVerify(request.email());
        return ResponseEntity.ok(passwordResetService.verifyOtp(request));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(request);
        return ResponseEntity.noContent().build();
    }
}
