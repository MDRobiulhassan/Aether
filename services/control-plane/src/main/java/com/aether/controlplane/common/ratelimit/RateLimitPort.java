package com.aether.controlplane.common.ratelimit;

public interface RateLimitPort {
    void check(RateLimitRule rule, String key);
}
