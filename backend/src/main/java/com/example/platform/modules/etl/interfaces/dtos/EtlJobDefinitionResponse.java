package com.example.platform.modules.etl.interfaces.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

public record EtlJobDefinitionResponse(
        UUID id,
        String name,
        String description,
        String sourceType,
        String sourceUrl,
        String cronExpression,
        boolean enabled,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
