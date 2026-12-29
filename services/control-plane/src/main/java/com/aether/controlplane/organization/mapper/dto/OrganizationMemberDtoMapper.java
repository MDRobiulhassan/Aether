package com.aether.controlplane.organization.mapper.dto;

import com.aether.controlplane.organization.dto.response.invite.MemberResponse;
import com.aether.controlplane.organization.entity.OrganizationMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrganizationMemberDtoMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "name", source = "user.name")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "role", source = "role.name")
    @Mapping(target = "joinedAt", source = "createdAt")
    MemberResponse toResponse(OrganizationMember member);
}
