package com.aether.controlplane.common.tenant;

import java.util.UUID;

public interface TenantAccessPort {
    boolean hasAccess(UUID tenantId, UUID userId);
}
