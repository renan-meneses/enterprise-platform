package com.example.platform.modules.ecommerce.interfaces.dtos;

import jakarta.validation.constraints.NotBlank;

public record CreateCategoryRequest(
    @NotBlank String name,
    String description
) {}
