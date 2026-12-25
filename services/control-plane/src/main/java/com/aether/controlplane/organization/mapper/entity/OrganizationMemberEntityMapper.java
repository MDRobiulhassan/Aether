package com.aether.controlplane.organization.mapper.entity;

import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.organization.entity.Organization;
import com.aether.controlplane.organization.entity.OrganizationMember;
import com.aether.controlplane.organization.entity.Role;
import lombok.experimental.UtilityClass;

@UtilityClass
public class OrganizationMemberEntityMapper {

    public static OrganizationMember toEntity(Organization organization, User user, Role role) {
        OrganizationMember member = new OrganizationMember();
        member.setOrganization(organization);
        member.setUser(user);
        member.setRole(role);
        return member;
    }
}
