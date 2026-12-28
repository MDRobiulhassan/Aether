package com.aether.controlplane.audit.service;

import com.aether.controlplane.audit.dto.response.AuditLogResponse;
import com.aether.controlplane.common.dto.PageResponse;

public interface AuditLogService {

    PageResponse<AuditLogResponse> listAuditLogs(int pageNumber, int pageSize);
}
