package com.aether.controlplane.organization.adapter;

import com.aether.controlplane.common.tenant.OrganizationMembershipPort;
import com.aether.controlplane.organization.repository.OrganizationMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class OrganizationMembershipAdapter implements OrganizationMembershipPort {

    private final OrganizationMemberRepository members;

    @Override
    @Transactional(readOnly = true)
    public boolean isMember(UUID organizationId, UUID userId) {
        return members.existsByOrganizationIdAndUserId(organizationId, userId);
    }
}
