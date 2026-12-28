package com.aether.controlplane.audit.mapper.entity;

import com.aether.controlplane.audit.entity.AuditLog;
import com.aether.controlplane.audit.enums.ActorType;
import com.aether.controlplane.audit.event.AuditEvent;
import lombok.experimental.UtilityClass;

import java.util.UUID;

@UtilityClass
public class AuditLogEntityMapper {

    public static AuditLog toUserActionEntity(UUID organizationId, UUID actorUserId, AuditEvent event) {
        return AuditLog.builder()
            .organizationId(organizationId)
            .actorUserId(actorUserId)
            .actorType(ActorType.USER)
            .action(event.action().getCode())
            .resourceType(event.action().getResourceType())
            .resourceId(event.resourceId())
            .metadata(event.metadata())
            .build();
    }
}
