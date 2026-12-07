package com.aether.controlplane.job.entity;

import com.aether.controlplane.common.entity.CreatedEntity;
import com.aether.controlplane.job.enums.AttemptStatus;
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
@Table(
    name = "job_attempts",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_job_attempt_number",
        columnNames = {"job_id", "attempt_number"}
    )
)
public class JobAttempt extends CreatedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(nullable = false)
    private short attemptNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AttemptStatus status;

    @Column(length = 100)
    private String workerId;

    private Instant startedAt;

    private Instant finishedAt;

    private Integer exitCode;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> result;

    @Column(columnDefinition = "TEXT")
    private String logStorageKey;

    private Long logSizeBytes;
}
