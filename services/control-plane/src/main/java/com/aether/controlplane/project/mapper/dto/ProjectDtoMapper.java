package com.aether.controlplane.project.mapper.dto;

import com.aether.controlplane.project.dto.response.ProjectResponse;
import com.aether.controlplane.project.entity.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProjectDtoMapper {

    @Mapping(target = "organizationId", source = "organization.id")
    ProjectResponse toResponse(Project project);
}
