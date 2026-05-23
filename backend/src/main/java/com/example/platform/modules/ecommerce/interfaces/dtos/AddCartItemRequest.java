package com.example.platform.modules.ecommerce.interfaces.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record AddCartItemRequest(
    @NotNull UUID productId,
    @Positive int quantity
) {}
