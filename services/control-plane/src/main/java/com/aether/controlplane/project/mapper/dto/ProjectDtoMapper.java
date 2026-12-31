package com.aether.controlplane.project.mapper.dto;

import com.aether.controlplane.project.dto.response.project.ProjectResponse;
import com.aether.controlplane.project.entity.Project;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProjectDtoMapper {

    ProjectResponse toResponse(Project project);
}
