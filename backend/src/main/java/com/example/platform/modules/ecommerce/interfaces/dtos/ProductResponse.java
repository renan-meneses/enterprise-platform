package com.example.platform.modules.ecommerce.interfaces.dtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProductResponse(
    UUID id,
    String name,
    String description,
    BigDecimal price,
    UUID categoryId,
    String imageUrl,
    String sku,
    int stockQuantity,
    int minStockQuantity,
    boolean enabled,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
