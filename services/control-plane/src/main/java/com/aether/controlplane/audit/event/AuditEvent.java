package com.aether.controlplane.audit.event;

import com.aether.controlplane.audit.enums.AuditAction;

import java.util.Map;
import java.util.UUID;

public record AuditEvent(AuditAction action, UUID resourceId, Map<String, Object> metadata) {
}
