package com.aether.controlplane.organization.repository;

import com.aether.controlplane.organization.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RoleRepository extends JpaRepository<Role, UUID> {
}
