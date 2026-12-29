package com.aether.controlplane.project.entity;

import com.aether.controlplane.common.entity.SoftDeletableEntity;
import com.aether.controlplane.common.exception.ConflictException;
import com.aether.controlplane.organization.entity.Organization;
import com.aether.controlplane.project.enums.ProjectStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Getter
@Setter
@NoArgsConstructor
@SQLRestriction("deleted_at IS NULL")
@Table(name = "projects")
public class Project extends SoftDeletableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 100)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProjectStatus status = ProjectStatus.ACTIVE;

    public void ensureModifiable() {
        if (status != ProjectStatus.ACTIVE) {
            throw new ConflictException("Only an active project can be changed.");
        }
    }

    public boolean archive() {
        return changeStatus(ProjectStatus.ACTIVE, ProjectStatus.ARCHIVED);
    }

    public boolean unarchive() {
        return changeStatus(ProjectStatus.ARCHIVED, ProjectStatus.ACTIVE);
    }

    private boolean changeStatus(ProjectStatus requiredStatus, ProjectStatus newStatus) {
        if (status == newStatus) {
            return false;
        }
        if (status != requiredStatus) {
            throw new ConflictException("This status change is not allowed.");
        }
        status = newStatus;
        return true;
    }
}
