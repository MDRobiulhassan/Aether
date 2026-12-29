package com.aether.controlplane.project.repository;

import com.aether.controlplane.project.entity.ProjectEnvironment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectEnvironmentRepository extends JpaRepository<ProjectEnvironment, UUID> {

    List<ProjectEnvironment> findByProjectIdOrderByNameAsc(UUID projectId);

    Optional<ProjectEnvironment> findByIdAndProjectId(UUID environmentId, UUID projectId);
}
