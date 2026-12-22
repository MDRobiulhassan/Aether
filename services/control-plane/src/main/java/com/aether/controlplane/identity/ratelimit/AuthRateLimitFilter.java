package com.aether.controlplane.identity.ratelimit;

import com.aether.controlplane.common.exception.TooManyRequestsException;
import com.aether.controlplane.common.ratelimit.RateLimitPort;
import com.aether.controlplane.common.ratelimit.RateLimitRule;
import com.aether.controlplane.identity.security.DelegatingSecurityErrorHandler;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;

public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final Map<String, RateLimitRule> RULES = Map.of(
        "/api/v1/auth/login", AuthRateLimits.LOGIN_IP,
        "/api/v1/auth/signup", AuthRateLimits.SIGNUP_IP,
        "/api/v1/auth/verify-email/resend", AuthRateLimits.OTP_SEND_IP,
        "/api/v1/auth/forgot-password", AuthRateLimits.OTP_SEND_IP,
        "/api/v1/auth/verify-otp", AuthRateLimits.OTP_VERIFY_IP,
        "/api/v1/auth/verify-email", AuthRateLimits.OTP_VERIFY_IP,
        "/api/v1/auth/reset-password", AuthRateLimits.OTP_VERIFY_IP
    );

    private final RateLimitPort limiter;
    private final DelegatingSecurityErrorHandler errorHandler;

    public AuthRateLimitFilter(RateLimitPort limiter, DelegatingSecurityErrorHandler errorHandler) {
        this.limiter = limiter;
        this.errorHandler = errorHandler;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !HttpMethod.POST.matches(request.getMethod())
            || !RULES.containsKey(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        try {
            limiter.check(RULES.get(request.getRequestURI()), request.getRemoteAddr());
        } catch (TooManyRequestsException e) {
            errorHandler.resolve(request, response, e);
            return;
        }
        chain.doFilter(request, response);
    }
}
