package com.aether.controlplane.job.entity;

import com.aether.controlplane.common.entity.AuditableEntity;
import com.aether.controlplane.job.enums.JobStatus;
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
@Table(
    name = "job_attempts",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_job_attempt_number",
            columnNames = {"job_id", "attempt_number"}
        )
    }
)
public class JobAttempt extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(name = "attempt_number", nullable = false)
    private short attemptNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private JobStatus status;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Column(name = "exit_code")
    private Integer exitCode;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> result;

    @Column(name = "log_storage_key", columnDefinition = "TEXT")
    private String logStorageKey;

    @Column(name = "log_size_bytes")
    private Long logSizeBytes;
}
