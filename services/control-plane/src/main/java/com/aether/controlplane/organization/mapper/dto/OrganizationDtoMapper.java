package com.aether.controlplane.organization.mapper.dto;

import com.aether.controlplane.organization.dto.response.organization.OrganizationResponse;
import com.aether.controlplane.organization.entity.OrganizationMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrganizationDtoMapper {

    @Mapping(target = "id", source = "organization.id")
    @Mapping(target = "name", source = "organization.name")
    @Mapping(target = "slug", source = "organization.slug")
    @Mapping(target = "description", source = "organization.description")
    @Mapping(target = "role", source = "role.name")
    OrganizationResponse toResponse(OrganizationMember membership);
}
