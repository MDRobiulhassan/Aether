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
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final Map<RequestMatcher, RateLimitRule> RULES = Map.of(
        post("/api/v1/auth/login"), AuthRateLimits.LOGIN_IP,
        post("/api/v1/auth/signup"), AuthRateLimits.SIGNUP_IP,
        post("/api/v1/auth/verifyEmail-email/resendVerificationEmail"), AuthRateLimits.OTP_SEND_IP,
        post("/api/v1/auth/forgot-password"), AuthRateLimits.OTP_SEND_IP,
        post("/api/v1/auth/verifyEmail-otp"), AuthRateLimits.OTP_VERIFY_IP,
        post("/api/v1/auth/verifyEmail-email"), AuthRateLimits.OTP_VERIFY_IP,
        post("/api/v1/auth/resetPassword-password"), AuthRateLimits.OTP_VERIFY_IP
    );

    private final RateLimitPort limiter;
    private final DelegatingSecurityErrorHandler errorHandler;

    public AuthRateLimitFilter(RateLimitPort limiter, DelegatingSecurityErrorHandler errorHandler) {
        this.limiter = limiter;
        this.errorHandler = errorHandler;
    }

    private static RequestMatcher post(String path) {
        return PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, path);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        Optional<RateLimitRule> rule = ruleFor(request);
        if (rule.isPresent()) {
            try {
                limiter.check(rule.get(), request.getRemoteAddr());
            } catch (TooManyRequestsException e) {
                errorHandler.resolve(request, response, e);
                return;
            }
        }
        chain.doFilter(request, response);
    }

    private Optional<RateLimitRule> ruleFor(HttpServletRequest request) {
        return RULES.entrySet().stream()
            .filter(entry -> entry.getKey().matches(request))
            .map(Map.Entry::getValue)
            .findFirst();
    }
}
