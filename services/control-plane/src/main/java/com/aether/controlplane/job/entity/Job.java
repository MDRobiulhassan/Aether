package com.aether.controlplane.job.entity;

import com.aether.controlplane.common.entity.AuditableEntity;
import com.aether.controlplane.job.enums.JobStatus;
import com.aether.controlplane.organization.entity.Organization;
import com.aether.controlplane.project.entity.Project;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "jobs")
public class Job extends AuditableEntity {

    @Version
    private long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(length = 150)
    private String name;

    @Column(nullable = false, length = 50)
    private String jobType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private Map<String, Object> payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private JobStatus status = JobStatus.PENDING;

    @Column(nullable = false)
    private short priority = 0;

    @Column(nullable = false)
    private short maxAttempts = 3;

    @Column(nullable = false)
    private short attemptCount = 0;

    @Column(nullable = false)
    private int timeoutSeconds = 300;

    @Column(nullable = false)
    private Instant nextRunAt;

    @Column(length = 100)
    private String lockedBy;

    private Instant lockedUntil;

    @Column(length = 128)
    private String idempotencyKey;

    private Instant startedAt;

    private Instant completedAt;
}
