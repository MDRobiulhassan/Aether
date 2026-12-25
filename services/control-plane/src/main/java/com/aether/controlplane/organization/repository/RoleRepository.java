package com.aether.controlplane.organization.repository;

import com.aether.controlplane.organization.entity.Role;
import com.aether.controlplane.organization.enums.RoleScope;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<Role, UUID> {
    Optional<Role> findByScopeAndName(RoleScope scope, String name);
}
