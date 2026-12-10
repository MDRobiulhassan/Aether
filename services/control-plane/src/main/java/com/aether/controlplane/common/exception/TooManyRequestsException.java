package com.aether.controlplane.common.exception;

import java.time.Duration;

public class TooManyRequestsException extends ApiException {

    private final Duration retryAfter;

    public TooManyRequestsException(Duration retryAfter) {
        super(ErrorCode.RATE_LIMITED, "Too many requests. Try again later.");
        this.retryAfter = retryAfter;
        with("retryAfterSeconds", retryAfter.toSeconds());
    }

    public Duration getRetryAfter() {
        return retryAfter;
    }
}
