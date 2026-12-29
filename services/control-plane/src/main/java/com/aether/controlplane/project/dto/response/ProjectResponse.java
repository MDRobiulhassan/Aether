package com.aether.controlplane.project.dto.response;

import com.aether.controlplane.project.enums.ProjectStatus;
import java.time.Instant;
import java.util.UUID;

public record ProjectResponse(
        UUID id,
        UUID organizationId,
        String name,
        String slug,
        String description,
        ProjectStatus status,
        Instant createdAt,
        Instant updatedAt) {
}
