package com.aether.controlplane.organization.component;

import com.aether.controlplane.common.security.AuthenticatedApiKey;
import com.aether.controlplane.common.security.CurrentActorProvider;
import com.aether.controlplane.common.tenant.TenantContext;
import com.aether.controlplane.organization.repository.OrganizationMemberRepository;
import com.aether.controlplane.project.enums.ApiKeyScope;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class OrganizationAuthorizer {

    private final OrganizationMemberRepository organizationMemberRepository;
    private final CurrentActorProvider currentActorProvider;

    @Transactional(readOnly = true)
    public boolean hasPermission(String permissionCode) {
        TenantContext.TenantIdentity tenantIdentity = TenantContext.current();
        if (tenantIdentity == null || tenantIdentity.tenantId() == null) {
            return false;
        }
        if (currentActorProvider.requireActor() instanceof AuthenticatedApiKey apiKey) {
            return apiKey.hasScope(permissionCode);
        }
        return organizationMemberRepository.hasPermission(
            tenantIdentity.tenantId(), tenantIdentity.userId(), permissionCode);
    }

    public boolean canReadProjects() {
        return !(currentActorProvider.requireActor() instanceof AuthenticatedApiKey apiKey)
            || apiKey.hasScope(ApiKeyScope.PROJECT_READ.getCode())
            || apiKey.hasScope(ApiKeyScope.PROJECT_MANAGE.getCode());
    }
}
