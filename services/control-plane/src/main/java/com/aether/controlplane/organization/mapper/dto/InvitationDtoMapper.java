package com.aether.controlplane.organization.mapper.dto;

import com.aether.controlplane.organization.dto.response.invite.InvitationResponse;
import com.aether.controlplane.organization.entity.OrganizationInvitation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InvitationDtoMapper {

    @Mapping(target = "role", source = "role.name")
    InvitationResponse toResponse(OrganizationInvitation invitation);
}
