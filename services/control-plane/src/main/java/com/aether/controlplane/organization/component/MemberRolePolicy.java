package com.aether.controlplane.organization.component;

import com.aether.controlplane.common.exception.ApiException;
import com.aether.controlplane.common.exception.ConflictException;
import com.aether.controlplane.common.exception.ErrorCode;
import com.aether.controlplane.organization.entity.OrganizationMember;
import com.aether.controlplane.organization.entity.Role;
import com.aether.controlplane.organization.enums.OrganizationRole;
import com.aether.controlplane.organization.repository.OrganizationMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MemberRolePolicy {

    private final OrganizationMemberRepository organizationMemberRepository;

    public void requireCanGrant(OrganizationMember actor, Role role) {
        if (isOwner(role) && !isOwner(actor.getRole())) {
            throw ownerOnlyException();
        }
    }

    public void requireCanManage(OrganizationMember actor, OrganizationMember target) {
        if (isOwner(target.getRole()) && !isOwner(actor.getRole())) {
            throw ownerOnlyException();
        }
    }

    public void requireAnotherOwner(OrganizationMember target) {
        if (!isOwner(target.getRole())) {
            return;
        }
        int ownerCount = organizationMemberRepository
            .lockByRole(target.getOrganization().getId(), target.getRole().getId())
            .size();
        if (ownerCount <= 1) {
            throw new ConflictException("An organization must keep at least one owner.");
        }
    }

    private boolean isOwner(Role role) {
        return OrganizationRole.OWNER.name().equals(role.getName());
    }

    private ApiException ownerOnlyException() {
        return new ApiException(ErrorCode.ACCESS_DENIED, "Only an owner can manage owners.");
    }
}
