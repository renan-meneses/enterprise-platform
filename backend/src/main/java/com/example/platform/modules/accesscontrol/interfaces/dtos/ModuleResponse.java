package com.example.platform.modules.accesscontrol.interfaces.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

public record ModuleResponse(
        UUID id,
        String code,
        String name,
        String description,
        boolean enabled,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
