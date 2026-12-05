package com.aether.controlplane.job;

import java.time.Instant;
import java.util.Map;

public record Job(
    String id,
    String projectId,
    String name,
    JobStatus status,
    Map<String, Object> payload,
    Integer priority,
    Instant createdAt,
    Instant completedAt
) {
}
