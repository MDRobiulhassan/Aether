package com.aether.controlplane.project.mapper.dto;

import com.aether.controlplane.project.dto.response.apikey.ApiKeyResponse;
import com.aether.controlplane.project.entity.ApiKey;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ApiKeyDtoMapper {

    @Mapping(target = "projectId", source = "project.id")
    ApiKeyResponse toResponse(ApiKey apiKey);
}
