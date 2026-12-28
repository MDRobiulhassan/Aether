package com.aether.controlplane.audit.entity;

import com.aether.controlplane.common.entity.CreatedEntity;
import com.aether.controlplane.audit.enums.ActorType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.net.InetAddress;
import java.util.Map;
import java.util.UUID;

@Entity
@Immutable
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Table(name = "audit_logs")
public class AuditLog extends CreatedEntity {

    private UUID organizationId;

    private UUID actorUserId;

    private UUID actorApiKeyId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ActorType actorType;

    @Column(nullable = false, length = 100)
    private String action;

    @Column(length = 50)
    private String resourceType;

    private UUID resourceId;

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> metadata;

    @JdbcTypeCode(SqlTypes.INET)
    private InetAddress ipAddress;

    @Column(columnDefinition = "TEXT")
    private String userAgent;
}
