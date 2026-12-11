package com.aether.controlplane.organization.repository;

import com.aether.controlplane.organization.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PermissionRepository extends JpaRepository<Permission, UUID> {
}
