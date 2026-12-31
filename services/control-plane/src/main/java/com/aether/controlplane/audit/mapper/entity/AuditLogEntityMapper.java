package com.aether.controlplane.audit.mapper.entity;

import com.aether.controlplane.audit.entity.AuditLog;
import com.aether.controlplane.audit.enums.ActorType;
import com.aether.controlplane.audit.event.AuditEvent;
import com.aether.controlplane.common.security.ActorPrincipal;
import com.aether.controlplane.common.security.AuthenticatedApiKey;
import com.aether.controlplane.common.security.AuthenticatedUser;
import lombok.experimental.UtilityClass;

import java.util.UUID;

@UtilityClass
public class AuditLogEntityMapper {

    public static AuditLog toEntity(UUID organizationId, ActorPrincipal actor, AuditEvent event) {
        AuditLog.AuditLogBuilder auditLogBuilder = AuditLog.builder()
            .organizationId(organizationId)
            .action(event.action().getCode())
            .resourceType(event.action().getResourceType())
            .resourceId(event.resourceId())
            .metadata(event.metadata());

        if (actor instanceof AuthenticatedApiKey apiKey) {
            return auditLogBuilder.actorType(ActorType.API_KEY).actorApiKeyId(apiKey.id()).build();
        }
        AuthenticatedUser user = (AuthenticatedUser) actor;
        return auditLogBuilder.actorType(ActorType.USER).actorUserId(user.id()).build();
    }
}
