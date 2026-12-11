package com.aether.controlplane.identity.repository;

import com.aether.controlplane.identity.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);

    Optional<User> findByEmailWithRolesAndPermissions(String email);

    Optional<User> findByIdWithRolesAndPermissions(UUID userId);
}
