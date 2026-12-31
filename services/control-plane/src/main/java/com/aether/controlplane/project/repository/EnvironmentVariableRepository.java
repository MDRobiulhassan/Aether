package com.aether.controlplane.project.repository;

import com.aether.controlplane.project.entity.EnvironmentVariable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnvironmentVariableRepository extends JpaRepository<EnvironmentVariable, UUID> {

    List<EnvironmentVariable> findByEnvironmentIdOrderByNameAsc(UUID environmentId);

    Optional<EnvironmentVariable> findByEnvironmentIdAndName(UUID environmentId, String name);
}
