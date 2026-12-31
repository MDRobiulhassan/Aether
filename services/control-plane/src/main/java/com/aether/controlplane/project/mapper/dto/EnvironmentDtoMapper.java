package com.aether.controlplane.project.mapper.dto;

import com.aether.controlplane.project.dto.response.environment.EnvironmentResponse;
import com.aether.controlplane.project.entity.ProjectEnvironment;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EnvironmentDtoMapper {

    EnvironmentResponse toResponse(ProjectEnvironment environment);
}
