package com.aether.controlplane.common.tenant;

import com.aether.controlplane.common.exception.ApiException;
import com.aether.controlplane.common.exception.ErrorCode;

import java.util.UUID;

public final class TenantContext {

    private static final ThreadLocal<Ctx> CONTEXT_HOLDER = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void set(UUID tenantId, UUID userId) {
        CONTEXT_HOLDER.set(new Ctx(tenantId, userId));
    }

    public static Ctx get() {
        return CONTEXT_HOLDER.get();
    }

    public static UUID requireTenantId() {
        Ctx ctx = CONTEXT_HOLDER.get();
        if (ctx == null || ctx.tenantId() == null) {
            throw new ApiException(ErrorCode.TENANT_REQUIRED, "The X-Tenant-Id header is required.");
        }
        return ctx.tenantId();
    }

    public static void clear() {
        CONTEXT_HOLDER.remove();
    }

    public record Ctx(UUID tenantId, UUID userId) {
    }
}
