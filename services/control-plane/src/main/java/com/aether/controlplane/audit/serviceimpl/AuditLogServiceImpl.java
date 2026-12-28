package com.aether.controlplane.audit.serviceimpl;

import com.aether.controlplane.audit.dto.response.AuditLogResponse;
import com.aether.controlplane.audit.mapper.dto.AuditLogDtoMapper;
import com.aether.controlplane.audit.repository.AuditLogRepository;
import com.aether.controlplane.audit.service.AuditLogService;
import com.aether.controlplane.common.dto.PageResponse;
import com.aether.controlplane.common.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final AuditLogDtoMapper auditLogDtoMapper;

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('audit:read')")
    @Transactional(readOnly = true)
    public PageResponse<AuditLogResponse> listAuditLogs(int pageNumber, int pageSize) {
        return PageResponse.from(auditLogRepository
            .findByOrganizationIdOrderByCreatedAtDescIdDesc(
                TenantContext.requireTenantId(), PageRequest.of(pageNumber, pageSize))
            .map(auditLogDtoMapper::toResponse));
    }
}
