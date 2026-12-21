package com.aether.controlplane.common.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Validation failed"),
    MALFORMED_REQUEST(HttpStatus.BAD_REQUEST, "Malformed request"),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "Resource not found"),
    CONFLICT(HttpStatus.CONFLICT, "Conflict"),
    RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "Too many requests"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error"),

    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "Authentication required"),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Invalid credentials"),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "Token expired"),
    TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "Token invalid"),
    REFRESH_TOKEN_REUSED(HttpStatus.UNAUTHORIZED, "Session revoked"),
    API_KEY_INVALID(HttpStatus.UNAUTHORIZED, "API key invalid"),

    ACCESS_DENIED(HttpStatus.FORBIDDEN, "Access denied"),
    ACCOUNT_SUSPENDED(HttpStatus.FORBIDDEN, "Account suspended"),
    EMAIL_NOT_VERIFIED(HttpStatus.FORBIDDEN, "Email not verified"),
    CSRF_REJECTED(HttpStatus.FORBIDDEN, "Request origin rejected"),

    EMAIL_ALREADY_REGISTERED(HttpStatus.CONFLICT, "Email already registered"),
    ONE_TIME_TOKEN_INVALID(HttpStatus.BAD_REQUEST, "Code invalid or expired"),

    DEVICE_AUTHORIZATION_PENDING(HttpStatus.BAD_REQUEST, "Authorization pending"),
    DEVICE_SLOW_DOWN(HttpStatus.BAD_REQUEST, "Polling too fast"),
    DEVICE_CODE_EXPIRED(HttpStatus.BAD_REQUEST, "Device code expired"),
    DEVICE_ACCESS_DENIED(HttpStatus.BAD_REQUEST, "Device authorization denied");

    private final HttpStatus status;
    private final String title;

    ErrorCode(HttpStatus status, String title) {
        this.status = status;
        this.title = title;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getTitle() {
        return title;
    }
}
