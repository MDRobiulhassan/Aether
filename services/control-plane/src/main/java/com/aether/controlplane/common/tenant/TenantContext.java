package com.aether.controlplane.common.tenant;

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

    public static void clear() {
        CONTEXT_HOLDER.remove();
    }

    public record Ctx(UUID tenantId, UUID userId) {
    }
}
