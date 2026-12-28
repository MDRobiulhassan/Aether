package com.aether.controlplane.audit.controller;

import com.aether.controlplane.audit.dto.response.AuditLogResponse;
import com.aether.controlplane.audit.service.AuditLogService;
import com.aether.controlplane.common.dto.PageResponse;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<?> listAuditLogs(
        @RequestParam(name = "page", defaultValue = "0") @Min(0) int pageNumber,
        @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int pageSize) {
        return ResponseEntity.ok(auditLogService.listAuditLogs(pageNumber, pageSize));
    }
}
