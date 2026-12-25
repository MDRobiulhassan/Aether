package com.aether.controlplane.organization.mapper.entity;

import com.aether.controlplane.organization.entity.Organization;
import com.aether.controlplane.organization.entity.OrganizationInvitation;
import com.aether.controlplane.organization.entity.Role;
import lombok.experimental.UtilityClass;

import java.time.Instant;

@UtilityClass
public class OrganizationInvitationEntityMapper {

    public static OrganizationInvitation toEntity(Organization organization, String email, Role role,
                                                  String tokenHash, Instant expiresAt) {
        OrganizationInvitation invitation = new OrganizationInvitation();
        invitation.setOrganization(organization);
        invitation.setEmail(email);
        invitation.setRole(role);
        invitation.setTokenHash(tokenHash);
        invitation.setExpiresAt(expiresAt);
        return invitation;
    }
}
