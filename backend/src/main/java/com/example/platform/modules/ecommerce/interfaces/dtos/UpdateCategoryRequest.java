package com.example.platform.modules.ecommerce.interfaces.dtos;

public record UpdateCategoryRequest(
    String name,
    String description,
    Boolean enabled
) {}
