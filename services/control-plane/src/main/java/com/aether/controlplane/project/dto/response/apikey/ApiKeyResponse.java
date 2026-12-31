package com.aether.controlplane.project.dto.response.apikey;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ApiKeyResponse(
    UUID id,
    String name,
    String keyPrefix,
    UUID projectId,
    List<String> scopes,
    Instant expiresAt,
    Instant lastUsedAt,
    Instant revokedAt,
    Instant createdAt
) {
}
