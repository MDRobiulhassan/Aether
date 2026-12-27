package com.aether.controlplane.common.tenant;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.orm.jpa.EntityManagerHolder;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public class TenantAwareTransactionManager extends JpaTransactionManager {

    public TenantAwareTransactionManager(EntityManagerFactory entityManagerFactory) {
        super(entityManagerFactory);
    }

    @Override
    protected void doBegin(Object transaction, TransactionDefinition definition) {
        super.doBegin(transaction, definition);

        TenantContext.TenantIdentity tenantIdentity = TenantContext.current();
        if (tenantIdentity == null) {
            return;
        }
        EntityManagerHolder entityManagerHolder = (EntityManagerHolder)
            TransactionSynchronizationManager.getResource(obtainEntityManagerFactory());
        RowLevelSecuritySettings.applyToCurrentTransaction(
            entityManagerHolder.getEntityManager(), tenantIdentity.tenantId(), tenantIdentity.userId());
    }
}
