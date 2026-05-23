package com.example.platform.modules.ecommerce.interfaces.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateProductRequest(
    @NotBlank String name,
    String description,
    @NotNull @Positive BigDecimal price,
    @NotNull UUID categoryId,
    String imageUrl,
    @NotBlank String sku,
    int stockQuantity,
    Integer minStockQuantity
) {}
