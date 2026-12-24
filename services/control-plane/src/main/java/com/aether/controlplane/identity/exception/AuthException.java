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

    public static AuthException tokenInvalid() {
        return new AuthException(ErrorCode.TOKEN_INVALID, "The token is invalid.");
    }

    public static AuthException refreshTokenReused() {
        return new AuthException(ErrorCode.REFRESH_TOKEN_REUSED, "Session is no longer valid. Please sign in again.");
    }

    public static AuthException accountSuspended() {
        return new AuthException(ErrorCode.ACCOUNT_SUSPENDED, "This account is suspended.");
    }

    public static AuthException emailNotVerified() {
        return new AuthException(ErrorCode.EMAIL_NOT_VERIFIED, "Verify your email address to continue.");
    }

    public static AuthException oneTimeTokenInvalid() {
        return new AuthException(ErrorCode.ONE_TIME_TOKEN_INVALID, "This code is invalid or has expired.");
    }
}
