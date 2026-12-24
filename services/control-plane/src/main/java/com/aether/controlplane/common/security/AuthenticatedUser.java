package com.aether.controlplane.common.security;

import com.aether.controlplane.common.tenant.TenantPrincipal;

import java.util.UUID;

public record AuthenticatedUser(UUID id) implements TenantPrincipal {

    @Override
    public UUID getUserId() {
        return id;
    }
}
