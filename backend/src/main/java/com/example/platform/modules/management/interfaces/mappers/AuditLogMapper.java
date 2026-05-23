package com.example.platform.modules.management.interfaces.mappers;

import com.example.platform.modules.management.domain.entities.AuditLog;
import com.example.platform.modules.management.interfaces.dtos.AuditLogResponse;
import org.springframework.stereotype.Component;

@Component
public class AuditLogMapper {

    public AuditLogResponse toResponse(AuditLog auditLog) {
        return new AuditLogResponse(
                auditLog.getId(),
                auditLog.getUserId(),
                auditLog.getUsername(),
                auditLog.getAction(),
                auditLog.getResource(),
                auditLog.getResourceId(),
                auditLog.getDetails(),
                auditLog.getIpAddress(),
                auditLog.getCorrelationId(),
                auditLog.getCreatedAt()
        );
    }
}
