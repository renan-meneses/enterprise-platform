package com.example.platform.modules.management.interfaces.controllers;

import com.example.platform.modules.management.application.services.AuditLogService;
import com.example.platform.modules.management.domain.entities.AuditLog;
import com.example.platform.modules.management.interfaces.dtos.AuditLogResponse;
import com.example.platform.modules.management.interfaces.mappers.AuditLogMapper;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/management/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;
    private final AuditLogMapper auditLogMapper;

    public AuditLogController(AuditLogService auditLogService, AuditLogMapper auditLogMapper) {
        this.auditLogService = auditLogService;
        this.auditLogMapper = auditLogMapper;
    }

    @GetMapping
    public ResponseEntity<Page<AuditLogResponse>> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<AuditLog> auditLogs = auditLogService.search(page, size);
        Page<AuditLogResponse> response = auditLogs.map(auditLogMapper::toResponse);
        return ResponseEntity.ok(response);
    }
}
