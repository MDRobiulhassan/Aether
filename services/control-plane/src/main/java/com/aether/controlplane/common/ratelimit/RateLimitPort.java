package com.aether.controlplane.common.ratelimit;

public interface RateLimitPort {
    void enforceLimit(RateLimitRule rateLimitRule, String clientKey);
}
