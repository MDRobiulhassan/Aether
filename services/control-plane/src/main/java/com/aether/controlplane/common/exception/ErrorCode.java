package com.aether.controlplane.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Validation failed"),
    MALFORMED_REQUEST(HttpStatus.BAD_REQUEST, "Malformed request"),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "Resource not found"),
    CONFLICT(HttpStatus.CONFLICT, "Conflict"),
    RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "Too many requests"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error"),

    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED, "Authentication required"),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Invalid credentials"),
    TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "Token invalid"),
    REFRESH_TOKEN_REUSED(HttpStatus.UNAUTHORIZED, "Session revoked"),

    ACCESS_DENIED(HttpStatus.FORBIDDEN, "Access denied"),
    ACCOUNT_SUSPENDED(HttpStatus.FORBIDDEN, "Account suspended"),
    EMAIL_NOT_VERIFIED(HttpStatus.FORBIDDEN, "Email not verified"),

    ONE_TIME_TOKEN_INVALID(HttpStatus.BAD_REQUEST, "Code invalid or expired"),

    TENANT_REQUIRED(HttpStatus.BAD_REQUEST, "Organization required");

    private final HttpStatus status;
    private final String title;

    ErrorCode(HttpStatus status, String title) {
        this.status = status;
        this.title = title;
    }
}
