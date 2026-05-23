package com.example.platform.modules.ecommerce.interfaces.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

public record CategoryResponse(
    UUID id,
    String name,
    String description,
    boolean enabled,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
