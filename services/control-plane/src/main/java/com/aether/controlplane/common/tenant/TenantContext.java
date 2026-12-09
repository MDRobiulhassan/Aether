package com.aether.controlplane.common.tenant;

import java.util.UUID;

public final class TenantContext {

    private static final ThreadLocal<Ctx> HOLDER = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void set(UUID orgId, UUID userId) {
        HOLDER.set(new Ctx(orgId, userId));
    }

    public static Ctx get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }

    public record Ctx(UUID orgId, UUID userId) {
    }
}
