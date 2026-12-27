package com.aether.controlplane.organization.component;

import com.aether.controlplane.common.tenant.TenantContext;
import com.aether.controlplane.organization.repository.OrganizationMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class OrganizationAuthorizer {

    private final OrganizationMemberRepository organizationMemberRepository;

    @Transactional(readOnly = true)
    public boolean hasPermission(String permissionCode) {
        TenantContext.TenantIdentity tenantIdentity = TenantContext.current();
        return tenantIdentity != null && tenantIdentity.tenantId() != null
            && organizationMemberRepository.hasPermission(
            tenantIdentity.tenantId(), tenantIdentity.userId(), permissionCode);
    }
}
