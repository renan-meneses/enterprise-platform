package com.example.platform.modules.management.application.services;

import com.example.platform.modules.management.domain.entities.AuditLog;
import com.example.platform.modules.management.domain.repositories.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public AuditLog log(UUID userId, String username, String action, String resource,
                        String resourceId, String details, String ipAddress, String correlationId) {
        AuditLog auditLog = AuditLog.builder()
                .userId(userId)
                .username(username)
                .action(action)
                .resource(resource)
                .resourceId(resourceId)
                .details(details)
                .ipAddress(ipAddress)
                .correlationId(correlationId)
                .build();
        return auditLogRepository.save(auditLog);
    }

    public Page<AuditLog> search(int page, int size) {
        return auditLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size));
    }
}
