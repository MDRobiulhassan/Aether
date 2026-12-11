package com.aether.controlplane.organization.repository;

import com.aether.controlplane.organization.entity.RolePermission;
import com.aether.controlplane.organization.entity.RolePermissionId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolePermissionRepository extends JpaRepository<RolePermission, RolePermissionId> {
}
