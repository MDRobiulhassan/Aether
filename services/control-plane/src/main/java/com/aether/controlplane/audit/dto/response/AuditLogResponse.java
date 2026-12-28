package com.aether.controlplane.audit.dto.response;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record AuditLogResponse(
    UUID id,
    UUID actorUserId,
    String action,
    String resourceType,
    UUID resourceId,
    Map<String, Object> metadata,
    Instant createdAt
) {
}
