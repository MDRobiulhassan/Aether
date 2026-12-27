package com.aether.controlplane.organization.component;

import com.aether.controlplane.common.exception.ResourceNotFoundException;
import com.aether.controlplane.common.tenant.TenantContext;
import com.aether.controlplane.organization.entity.OrganizationMember;
import com.aether.controlplane.organization.repository.OrganizationMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MembershipFinder {

    private final OrganizationMemberRepository organizationMemberRepository;

    public OrganizationMember findByUserId(UUID userId) {
        return organizationMemberRepository
            .findByOrganizationIdAndUserId(TenantContext.requireTenantId(), userId)
            .orElseThrow(() -> new ResourceNotFoundException("Member"));
    }

    public OrganizationMember findByMemberId(UUID memberId) {
        return organizationMemberRepository
            .findByIdAndOrganizationId(memberId, TenantContext.requireTenantId())
            .orElseThrow(() -> new ResourceNotFoundException("Member"));
    }
}
