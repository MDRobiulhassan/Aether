package com.aether.controlplane.audit.dto.response;

import com.aether.controlplane.audit.enums.ActorType;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record AuditLogResponse(
    UUID id,
    ActorType actorType,
    UUID actorUserId,
    UUID actorApiKeyId,
    String action,
    String resourceType,
    UUID resourceId,
    Map<String, Object> metadata,
    Instant createdAt
) {
}
