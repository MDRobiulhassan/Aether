package com.aether.controlplane.common.entity;

import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@MappedSuperclass
public abstract class SoftDeletableEntity extends AuditableEntity {

    private Instant deletedAt;

    private UUID deletedBy;

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public void softDelete(UUID deletedByUserId) {
        if (deletedAt != null) {
            return;
        }
        this.deletedAt = Instant.now();
        this.deletedBy = deletedByUserId;
    }

    public void restore() {
        this.deletedAt = null;
        this.deletedBy = null;
    }
}
