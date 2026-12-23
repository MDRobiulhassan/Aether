package com.aether.controlplane.identity.security;

import com.aether.controlplane.identity.config.JwtProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class CookieUtil {

    public static final String ACCESS_COOKIE = "access_token";
    public static final String REFRESH_COOKIE = "refresh_token";
    public static final String OAUTH_STATE_COOKIE = "oauth_state";
    private static final String REFRESH_PATH = "/api/v1/auth";
    private static final String OAUTH_PATH = "/api/v1/auth/oauth2";
    private final JwtProperties jwtProperties;
    private final boolean cookieSecure;
    private final String cookieSameSite;

    public CookieUtil(JwtProperties jwtProperties,
                      @Value("${aether.security.cookie.secure}") boolean cookieSecure,
                      @Value("${aether.security.cookie.same-site}") String cookieSameSite) {
        this.jwtProperties = jwtProperties;
        this.cookieSecure = cookieSecure;
        this.cookieSameSite = cookieSameSite;
    }

    public ResponseCookie createAccessCookie(String token) {
        return build(ACCESS_COOKIE, token, "/", cookieSameSite, jwtProperties.accessTtl());
    }

    public ResponseCookie createRefreshCookie(String token) {
        return build(REFRESH_COOKIE, token, REFRESH_PATH, refreshSameSite(), jwtProperties.refreshTtl());
    }

    public ResponseCookie createOAuthStateCookie(String state, Duration maxAge) {
        return build(OAUTH_STATE_COOKIE, state, OAUTH_PATH, "Lax", maxAge);
    }

    public ResponseCookie clearAccessCookie() {
        return build(ACCESS_COOKIE, "", "/", cookieSameSite, Duration.ZERO);
    }

    public ResponseCookie clearRefreshCookie() {
        return build(REFRESH_COOKIE, "", REFRESH_PATH, refreshSameSite(), Duration.ZERO);
    }

    private String refreshSameSite() {
        return "None".equalsIgnoreCase(cookieSameSite) ? "None" : "Strict";
    }

    private ResponseCookie build(String name, String value, String path, String sameSite, Duration maxAge) {
        return ResponseCookie.from(name, value)
            .httpOnly(true)
            .secure(cookieSecure)
            .path(path)
            .sameSite(sameSite)
            .maxAge(maxAge)
            .build();
    }
}
