package com.aether.controlplane.organization.mapper.entity;

import com.aether.controlplane.organization.dto.request.organization.CreateOrganizationRequest;
import com.aether.controlplane.organization.entity.Organization;
import lombok.experimental.UtilityClass;

@UtilityClass
public class OrganizationEntityMapper {

    public static Organization toEntity(CreateOrganizationRequest request) {
        Organization organization = new Organization();
        organization.setName(request.name().trim());
        organization.setSlug(request.slug());
        organization.setDescription(request.description());
        return organization;
    }
}
