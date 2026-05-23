package com.example.platform.modules.management.interfaces.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

public record AuditLogResponse(
        UUID id,
        UUID userId,
        String username,
        String action,
        String resource,
        String resourceId,
        String details,
        String ipAddress,
        String correlationId,
        LocalDateTime createdAt
) {
}
