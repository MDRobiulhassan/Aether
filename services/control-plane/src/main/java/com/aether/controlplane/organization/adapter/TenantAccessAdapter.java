package com.aether.controlplane.organization.adapter;

import com.aether.controlplane.common.tenant.TenantAccessPort;
import com.aether.controlplane.organization.repository.OrganizationMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class TenantAccessAdapter implements TenantAccessPort {

    private final OrganizationMemberRepository organizationMemberRepository;

    @Override
    @Transactional(readOnly = true)
    public boolean hasAccess(UUID tenantId, UUID userId) {
        return organizationMemberRepository.existsByOrganizationIdAndUserId(tenantId, userId);
    }
}
