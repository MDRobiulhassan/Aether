package com.aether.controlplane.project.mapper.entity;

import com.aether.controlplane.organization.entity.Organization;
import com.aether.controlplane.project.dto.request.CreateProjectRequest;
import com.aether.controlplane.project.entity.Project;
import com.aether.controlplane.project.enums.ProjectStatus;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ProjectEntityMapper {

    public Project toEntity(Organization organization, CreateProjectRequest request) {
        return Project.builder()
                .organization(organization)
                .name(request.name().trim())
                .slug(request.slug())
                .description(request.description())
                .status(ProjectStatus.ACTIVE)
                .build();
    }
}
