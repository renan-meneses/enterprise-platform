package com.example.platform.modules.accesscontrol.interfaces.dtos;

import java.time.LocalDateTime;

public record RoleResponse(
        Long id,
        String code,
        String name,
        String description,
        boolean enabled,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
