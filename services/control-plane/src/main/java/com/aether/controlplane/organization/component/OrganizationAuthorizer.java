package com.aether.controlplane.organization.component;

import com.aether.controlplane.common.tenant.TenantContext;
import com.aether.controlplane.organization.repository.OrganizationMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class OrganizationAuthorizer {

    private final OrganizationMemberRepository members;

    @Transactional(readOnly = true)
    public boolean hasPermission(String code) {
        TenantContext.Ctx ctx = TenantContext.get();
        return ctx != null && ctx.tenantId() != null
            && members.hasPermission(ctx.tenantId(), ctx.userId(), code);
    }
}
