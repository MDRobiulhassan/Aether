package com.aether.controlplane.identity.ratelimit;

import com.aether.controlplane.common.ratelimit.RateLimitPort;
import com.aether.controlplane.common.security.TokenHasher;
import com.aether.controlplane.identity.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AuthRateLimiter {

    private final RateLimitPort rateLimitPort;

    public void enforceLoginLimit(String email) {
        rateLimitPort.enforceLimit(AuthRateLimits.LOGIN_ACCOUNT, buildAccountKey(email));
    }

    public void enforceOtpSendLimit(String email) {
        rateLimitPort.enforceLimit(AuthRateLimits.OTP_SEND_ACCOUNT, buildAccountKey(email));
    }

    public void enforceOtpVerifyLimit(String email) {
        rateLimitPort.enforceLimit(AuthRateLimits.OTP_VERIFY_ACCOUNT, buildAccountKey(email));
    }

    public void enforcePasswordChangeLimit(UUID userId) {
        rateLimitPort.enforceLimit(AuthRateLimits.PASSWORD_CHANGE_ACCOUNT, userId.toString());
    }

    private String buildAccountKey(String email) {
        return TokenHasher.sha256Hex(User.normalizeEmail(email));
    }
}
