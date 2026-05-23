package com.example.platform.modules.accesscontrol.interfaces.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

public record AccessRuleResponse(
        UUID id,
        String moduleCode,
        String resource,
        String action,
        String requiredPermission,
        boolean enabled,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
