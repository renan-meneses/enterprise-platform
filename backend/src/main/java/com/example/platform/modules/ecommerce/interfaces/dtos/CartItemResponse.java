package com.example.platform.modules.ecommerce.interfaces.dtos;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemResponse(
    UUID id,
    UUID productId,
    String productName,
    BigDecimal unitPrice,
    int quantity
) {}
