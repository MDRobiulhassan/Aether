package com.aether.controlplane.project.dto.response.environment;

import java.time.Instant;
import java.util.UUID;

public record EnvironmentResponse(UUID id, String name, Instant createdAt) {
}
