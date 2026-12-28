package com.aether.controlplane.audit.mapper.dto;

import com.aether.controlplane.audit.dto.response.AuditLogResponse;
import com.aether.controlplane.audit.entity.AuditLog;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuditLogDtoMapper {

    AuditLogResponse toResponse(AuditLog auditLog);
}
