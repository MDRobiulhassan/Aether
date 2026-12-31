package com.aether.controlplane.audit.listener;

import com.aether.controlplane.audit.event.AuditEvent;
import com.aether.controlplane.audit.mapper.entity.AuditLogEntityMapper;
import com.aether.controlplane.audit.repository.AuditLogRepository;
import com.aether.controlplane.common.security.CurrentActorProvider;
import com.aether.controlplane.common.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class AuditEventListener {

    private final AuditLogRepository auditLogRepository;
    private final CurrentActorProvider currentActorProvider;

    @EventListener
    @Transactional(propagation = Propagation.MANDATORY)
    public void recordAuditEvent(AuditEvent event) {
        auditLogRepository.save(AuditLogEntityMapper.toEntity(
            TenantContext.requireTenantId(), currentActorProvider.requireActor(), event));
    }
}
