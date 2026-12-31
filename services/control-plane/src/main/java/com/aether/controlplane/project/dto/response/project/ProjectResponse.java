package com.aether.controlplane.project.dto.response.project;

import com.aether.controlplane.project.enums.ProjectStatus;

import java.time.Instant;
import java.util.UUID;

public record ProjectResponse(
    UUID id,
    String name,
    String slug,
    String description,
    ProjectStatus status,
    Instant createdAt
) {
}
