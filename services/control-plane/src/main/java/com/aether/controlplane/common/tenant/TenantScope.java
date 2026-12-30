package com.aether.controlplane.common.tenant;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class TenantScope {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional(propagation = Propagation.MANDATORY)
    public void enter(UUID tenantId, UUID userId) {
        TenantContext.set(tenantId, userId);
        RowLevelSecuritySettings.applyToCurrentTransaction(entityManager, tenantId, userId);
    }
}
