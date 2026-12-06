package com.aether.controlplane.organization.entity;

import com.aether.controlplane.common.entity.AuditableEntity;
import com.aether.controlplane.identity.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Entity
@Table(
    name = "organization_members",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_organization_member",
            columnNames = {"organization_id", "user_id"}
        )
    }
)
public class OrganizationMember extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Column(name = "joined_at", nullable = false)
    private java.time.Instant joinedAt;
}
