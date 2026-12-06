package com.aether.controlplane.job.entity;

import com.aether.controlplane.common.entity.AuditableEntity;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.job.enums.JobStatus;
import com.aether.controlplane.project.entity.Project;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "jobs")
public class Job extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "submitted_by", nullable = false)
    private User submittedBy;

    @Column(length = 150)
    private String name;

    @Column(name = "job_type", nullable = false, length = 50)
    private String jobType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private JobStatus status = JobStatus.PENDING;

    @Column(nullable = false)
    private short priority = 0;

    @Column(name = "max_attempts", nullable = false)
    private short maxAttempts = 3;

    @Column(name = "timeout_seconds", nullable = false)
    private int timeoutSeconds = 300;

    @Column(name = "scheduled_at")
    private Instant scheduledAt;

    @Column(name = "idempotency_key", length = 255)
    private String idempotencyKey;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;
}
