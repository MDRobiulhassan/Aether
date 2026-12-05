package com.aether.controlplane.job;

import java.util.Map;

public record SubmitJobRequest(
    String name,
    Map<String, Object> payload,
    Integer priority,
    Integer timeoutSeconds,
    Integer maxRetries
) {
}
