package com.aether.controlplane.identity.exception;

import com.aether.controlplane.common.exception.ApiException;
import com.aether.controlplane.common.exception.ErrorCode;

public final class AuthException extends ApiException {

    private AuthException(ErrorCode code, String detail) {
        super(code, detail);
    }

    public static AuthException invalidCredentials() {
        return new AuthException(ErrorCode.INVALID_CREDENTIALS, "Invalid email or password.");
    }

    public static AuthException unauthenticated() {
        return new AuthException(ErrorCode.UNAUTHENTICATED, "Authentication is required.");
    }

    public static AuthException tokenExpired() {
        return new AuthException(ErrorCode.TOKEN_EXPIRED, "The access token has expired.");
    }

    public static AuthException tokenInvalid() {
        return new AuthException(ErrorCode.TOKEN_INVALID, "The token is invalid.");
    }

    public static AuthException refreshTokenReused() {
        return new AuthException(ErrorCode.REFRESH_TOKEN_REUSED, "Session is no longer valid. Please sign in again.");
    }

    public static AuthException apiKeyInvalid() {
        return new AuthException(ErrorCode.API_KEY_INVALID, "The API key is invalid.");
    }

    public static AuthException accessDenied() {
        return new AuthException(ErrorCode.ACCESS_DENIED, "You do not have permission to perform this action.");
    }

    public static AuthException accountSuspended() {
        return new AuthException(ErrorCode.ACCOUNT_SUSPENDED, "This account is suspended.");
    }

    public static AuthException emailNotVerified() {
        return new AuthException(ErrorCode.EMAIL_NOT_VERIFIED, "Verify your email address to continue.");
    }

    public static AuthException csrfRejected() {
        return new AuthException(ErrorCode.CSRF_REJECTED, "Request origin is not allowed.");
    }

    public static AuthException emailAlreadyRegistered() {
        return new AuthException(ErrorCode.EMAIL_ALREADY_REGISTERED, "An account with this email already exists.");
    }

    public static AuthException oneTimeTokenInvalid() {
        return new AuthException(ErrorCode.ONE_TIME_TOKEN_INVALID, "This link is invalid or has expired.");
    }

    public static AuthException deviceAuthorizationPending() {
        return new AuthException(ErrorCode.DEVICE_AUTHORIZATION_PENDING, "Waiting for the user to approve.");
    }

    public static AuthException deviceSlowDown() {
        return new AuthException(ErrorCode.DEVICE_SLOW_DOWN, "Polling too fast. Increase the interval.");
    }

    public static AuthException deviceCodeExpired() {
        return new AuthException(ErrorCode.DEVICE_CODE_EXPIRED, "The device code has expired.");
    }

    public static AuthException deviceAccessDenied() {
        return new AuthException(ErrorCode.DEVICE_ACCESS_DENIED, "The request was denied.");
    }
}
