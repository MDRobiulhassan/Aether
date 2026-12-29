package com.aether.controlplane.project.repository;

import com.aether.controlplane.project.entity.Project;
import com.aether.controlplane.project.enums.ProjectStatus;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    Page<Project> findByOrganizationIdOrderByCreatedAtDescIdDesc(UUID organizationId, Pageable pageable);

    Page<Project> findByOrganizationIdAndStatusOrderByCreatedAtDescIdDesc(
            UUID organizationId, ProjectStatus status, Pageable pageable);

    Optional<Project> findByIdAndOrganizationId(UUID id, UUID organizationId);
}
