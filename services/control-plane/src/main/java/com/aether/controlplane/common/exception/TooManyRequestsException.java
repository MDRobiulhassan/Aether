package com.aether.controlplane.common.exception;

import lombok.Getter;

import java.time.Duration;

@Getter
public class TooManyRequestsException extends ApiException {

    private final Duration retryAfter;

    public TooManyRequestsException(Duration retryAfter) {
        super(ErrorCode.RATE_LIMITED, "Too many requests. Try again later.");
        this.retryAfter = retryAfter;
        withExtension("retryAfterSeconds", retryAfter.toSeconds());
    }
}
