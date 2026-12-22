package com.aether.controlplane.common.tenant;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.orm.jpa.EntityManagerHolder;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public class TenantAwareTransactionManager extends JpaTransactionManager {

    public TenantAwareTransactionManager(EntityManagerFactory emf) {
        super(emf);
    }

    @Override
    protected void doBegin(Object transaction, TransactionDefinition definition) {
        super.doBegin(transaction, definition);

        TenantContext.Ctx ctx = TenantContext.get();
        if (ctx == null) { return; }
        String org = ctx != null && ctx.tenantId() != null ? ctx.tenantId().toString() : "";
        String user = ctx != null && ctx.userId() != null ? ctx.userId().toString() : "";

        EntityManagerHolder holder = (EntityManagerHolder)
            TransactionSynchronizationManager.getResource(obtainEntityManagerFactory());
        EntityManager manager = holder.getEntityManager();
        manager.createNativeQuery(
                "select set_config('app.current_org_id', ?1, true), "
                    + "set_config('app.current_user_id', ?2, true)")
            .setParameter(1, org)
            .setParameter(2, user)
            .getSingleResult();
    }
}
