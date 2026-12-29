package com.aether.controlplane.project.mapper.entity;

import com.aether.controlplane.organization.entity.Organization;
import com.aether.controlplane.project.dto.request.project.CreateProjectRequest;
import com.aether.controlplane.project.entity.Project;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ProjectEntityMapper {

    public static Project toEntity(Organization organization, CreateProjectRequest request) {
        Project project = new Project();
        project.setOrganization(organization);
        project.setName(request.name().trim());
        project.setSlug(request.slug());
        project.setDescription(request.description());
        return project;
    }
}
