package com.aether.controlplane.organization.entity;

import com.aether.controlplane.common.entity.AuditableEntity;
import com.aether.controlplane.organization.enums.RoleScope;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
    name = "roles",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_role_scope_name",
        columnNames = {"scope", "name"}
    )
)
public class Role extends AuditableEntity {

    @Column(nullable = false, length = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RoleScope scope;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_system", nullable = false)
    private boolean system = false;
}
