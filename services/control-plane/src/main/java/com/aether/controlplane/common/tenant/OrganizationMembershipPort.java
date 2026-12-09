package com.aether.controlplane.common.tenant;

import java.util.UUID;

public interface OrganizationMembershipPort {
    boolean isMember(UUID organizationId, UUID userId);
}
