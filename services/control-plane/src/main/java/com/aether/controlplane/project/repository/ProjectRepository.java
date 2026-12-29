package com.aether.controlplane.project.repository;

import com.aether.controlplane.project.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    Optional<Project> findByIdAndOrganizationId(UUID projectId, UUID organizationId);

    Page<Project> findByOrganizationIdOrderByNameAscIdAsc(UUID organizationId, Pageable pageable);
}
