package com.aether.controlplane.common.ratelimit;

import java.time.Duration;

public record RateLimitRule(String name, int limit, Duration window) {
}
