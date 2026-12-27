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
        postMatcher("/api/v1/auth/login"), AuthRateLimits.LOGIN_IP,
        postMatcher("/api/v1/auth/signup"), AuthRateLimits.SIGNUP_IP,
        postMatcher("/api/v1/auth/verify-email/resend"), AuthRateLimits.OTP_SEND_IP,
        postMatcher("/api/v1/auth/forgot-password"), AuthRateLimits.OTP_SEND_IP,
        postMatcher("/api/v1/auth/verify-otp"), AuthRateLimits.OTP_VERIFY_IP,
        postMatcher("/api/v1/auth/verify-email"), AuthRateLimits.OTP_VERIFY_IP,
        postMatcher("/api/v1/auth/reset-password"), AuthRateLimits.OTP_VERIFY_IP
    );

    private final RateLimitPort rateLimitPort;
    private final DelegatingSecurityErrorHandler securityErrorHandler;

    public AuthRateLimitFilter(RateLimitPort rateLimitPort,
                               DelegatingSecurityErrorHandler securityErrorHandler) {
        this.rateLimitPort = rateLimitPort;
        this.securityErrorHandler = securityErrorHandler;
    }

    private static RequestMatcher postMatcher(String path) {
        return PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, path);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Optional<RateLimitRule> matchingRule = findRule(request);
        if (matchingRule.isPresent()) {
            try {
                rateLimitPort.enforceLimit(matchingRule.get(), request.getRemoteAddr());
            } catch (TooManyRequestsException exception) {
                securityErrorHandler.resolve(request, response, exception);
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    private Optional<RateLimitRule> findRule(HttpServletRequest request) {
        return RULES.entrySet().stream()
            .filter(entry -> entry.getKey().matches(request))
            .map(Map.Entry::getValue)
            .findFirst();
    }
}
