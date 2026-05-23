package com.example.platform.modules.ecommerce.interfaces.dtos;

import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record UpdateProductRequest(
    String name,
    String description,
    @Positive BigDecimal price,
    UUID categoryId,
    String imageUrl,
    String sku,
    Integer minStockQuantity,
    Boolean enabled
) {}
