package com.example.platform.modules.ecommerce.interfaces.dtos;

import jakarta.validation.constraints.NotBlank;

public record CreateOrderRequest(
    @NotBlank String shippingAddress,
    String notes
) {}
