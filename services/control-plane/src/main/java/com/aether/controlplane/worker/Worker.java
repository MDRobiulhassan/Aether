package com.aether.controlplane.worker;

import java.time.Instant;
import java.util.Set;

public record Worker(
    String id,
    String name,
    WorkerStatus status,
    Set<String> supportedJobTypes,
    Instant lastHeartbeatAt,
    Integer maxConcurrency
) {
}
