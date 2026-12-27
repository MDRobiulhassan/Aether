package com.aether.controlplane.common.tenant;

import com.aether.controlplane.common.exception.ApiException;
import com.aether.controlplane.common.exception.ErrorCode;

import java.util.UUID;

public final class TenantContext {

    private static final ThreadLocal<TenantIdentity> CONTEXT_HOLDER = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void set(UUID tenantId, UUID userId) {
        CONTEXT_HOLDER.set(new TenantIdentity(tenantId, userId));
    }

    public static TenantIdentity current() {
        return CONTEXT_HOLDER.get();
    }

    public static UUID requireTenantId() {
        TenantIdentity tenantIdentity = CONTEXT_HOLDER.get();
        if (tenantIdentity == null || tenantIdentity.tenantId() == null) {
            throw new ApiException(ErrorCode.TENANT_REQUIRED, "The X-Tenant-Id header is required.");
        }
        return tenantIdentity.tenantId();
    }

    public static void clear() {
        CONTEXT_HOLDER.remove();
    }

    public record TenantIdentity(UUID tenantId, UUID userId) {
    }
}
