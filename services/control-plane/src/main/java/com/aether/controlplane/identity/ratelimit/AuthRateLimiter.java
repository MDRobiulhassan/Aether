package com.aether.controlplane.identity.ratelimit;

import com.aether.controlplane.common.ratelimit.RateLimitPort;
import com.aether.controlplane.identity.component.TokenHasher;
import com.aether.controlplane.identity.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AuthRateLimiter {

    private final RateLimitPort limiter;

    public void login(String email) {
        limiter.check(AuthRateLimits.LOGIN_ACCOUNT, accountKey(email));
    }

    public void otpSend(String email) {
        limiter.check(AuthRateLimits.OTP_SEND_ACCOUNT, accountKey(email));
    }

    public void otpVerify(String email) {
        limiter.check(AuthRateLimits.OTP_VERIFY_ACCOUNT, accountKey(email));
    }

    private String accountKey(String email) {
        return TokenHasher.sha256Hex(User.normalizeEmail(email));
    }

    public void passwordChange(UUID userId) {limiter.check(AuthRateLimits.PASSWORD_CHANGE_ACCOUNT, userId.toString());}
}
