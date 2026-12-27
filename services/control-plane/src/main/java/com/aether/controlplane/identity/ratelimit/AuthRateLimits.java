package com.aether.controlplane.identity.ratelimit;

import com.aether.controlplane.common.ratelimit.RateLimitRule;

import java.time.Duration;

public final class AuthRateLimits {

    public static final RateLimitRule LOGIN_IP =
        new RateLimitRule("login-ip", 10, Duration.ofMinutes(1));
    public static final RateLimitRule SIGNUP_IP =
        new RateLimitRule("signup-ip", 10, Duration.ofHours(1));
    public static final RateLimitRule OTP_SEND_IP =
        new RateLimitRule("otp-send-ip", 10, Duration.ofMinutes(15));
    public static final RateLimitRule OTP_VERIFY_IP =
        new RateLimitRule("otp-verify-ip", 20, Duration.ofMinutes(15));
    public static final RateLimitRule PASSWORD_CHANGE_ACCOUNT =
        new RateLimitRule("password-change-account", 5, Duration.ofMinutes(15));
    public static final RateLimitRule LOGIN_ACCOUNT =
        new RateLimitRule("login-account", 20, Duration.ofMinutes(15));
    public static final RateLimitRule OTP_SEND_ACCOUNT =
        new RateLimitRule("otp-send-account", 3, Duration.ofMinutes(15));
    public static final RateLimitRule OTP_VERIFY_ACCOUNT =
        new RateLimitRule("otp-verify-account", 5, Duration.ofMinutes(15));

    private AuthRateLimits() {
    }
}
