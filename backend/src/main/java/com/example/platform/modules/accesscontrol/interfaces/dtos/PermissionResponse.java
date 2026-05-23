package com.example.platform.modules.accesscontrol.interfaces.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

public record PermissionResponse(
        UUID id,
        String code,
        String name,
        String description,
        String moduleCode,
        boolean enabled,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
