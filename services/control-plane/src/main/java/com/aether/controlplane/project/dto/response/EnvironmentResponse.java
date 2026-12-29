package com.aether.controlplane.project.dto.response;

import java.time.Instant;
import java.util.UUID;

public record EnvironmentResponse(UUID id, String name, Instant createdAt) {
}
