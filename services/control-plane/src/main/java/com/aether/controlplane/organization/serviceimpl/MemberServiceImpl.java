package com.aether.controlplane.organization.serviceimpl;

import com.aether.controlplane.common.tenant.TenantContext;
import com.aether.controlplane.organization.component.MemberRolePolicy;
import com.aether.controlplane.organization.component.MembershipFinder;
import com.aether.controlplane.organization.component.RoleFinder;
import com.aether.controlplane.organization.dto.request.ChangeRoleRequest;
import com.aether.controlplane.organization.dto.response.MemberResponse;
import com.aether.controlplane.organization.entity.OrganizationMember;
import com.aether.controlplane.organization.entity.Role;
import com.aether.controlplane.organization.mapper.dto.OrganizationMemberDtoMapper;
import com.aether.controlplane.organization.repository.OrganizationMemberRepository;
import com.aether.controlplane.organization.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {

    private final OrganizationMemberRepository organizationMemberRepository;
    private final MembershipFinder membershipFinder;
    private final MemberRolePolicy memberRolePolicy;
    private final RoleFinder roleFinder;
    private final OrganizationMemberDtoMapper organizationMemberMapper;

    @Override
    @Transactional(readOnly = true)
    public List<MemberResponse> listMembers() {
        return organizationMemberRepository
            .findAllOfOrganization(TenantContext.requireTenantId())
            .stream()
            .map(organizationMemberMapper::toResponse)
            .toList();
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('member:manage')")
    @Transactional
    public MemberResponse changeMemberRole(UUID actorUserId, UUID memberId, ChangeRoleRequest request) {
        OrganizationMember actor = membershipFinder.ofUser(actorUserId);
        OrganizationMember target = membershipFinder.byId(memberId);
        Role newRole = roleFinder.get(request.role());
        validateRoleChange(actor, target, newRole);
        applyRoleChange(target, newRole);
        return organizationMemberMapper.toResponse(target);
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('member:manage')")
    @Transactional
    public void removeMember(UUID actorUserId, UUID memberId) {
        OrganizationMember actor = membershipFinder.ofUser(actorUserId);
        OrganizationMember target = membershipFinder.byId(memberId);
        memberRolePolicy.requireCanManage(actor, target);
        deleteMember(target);
    }

    @Override
    @Transactional
    public void leaveOrganization(UUID userId) {
        deleteMember(membershipFinder.ofUser(userId));
    }

    private void validateRoleChange(OrganizationMember actor, OrganizationMember target, Role newRole) {
        memberRolePolicy.requireCanManage(actor, target);
        memberRolePolicy.requireCanGrant(actor, newRole);
        if (!newRole.equals(target.getRole())) {
            memberRolePolicy.requireAnotherOwner(target);
        }
    }

    private void applyRoleChange(OrganizationMember target, Role newRole) {
        if (!newRole.equals(target.getRole())) {
            target.setRole(newRole);
        }
    }

    private void deleteMember(OrganizationMember member) {
        memberRolePolicy.requireAnotherOwner(member);
        organizationMemberRepository.delete(member);
    }
}
