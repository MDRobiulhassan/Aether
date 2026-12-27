package com.aether.controlplane.common.tenant;

import jakarta.persistence.EntityManager;

import java.util.Objects;
import java.util.UUID;

final class RowLevelSecuritySettings {

    private RowLevelSecuritySettings() {
    }

    static void applyToCurrentTransaction(EntityManager entityManager, UUID tenantId, UUID userId) {
        entityManager.createNativeQuery(
                "select set_config('app.current_org_id', ?1, true), "
                    + "set_config('app.current_user_id', ?2, true)")
            .setParameter(1, Objects.toString(tenantId, ""))
            .setParameter(2, Objects.toString(userId, ""))
            .getSingleResult();
    }
}
