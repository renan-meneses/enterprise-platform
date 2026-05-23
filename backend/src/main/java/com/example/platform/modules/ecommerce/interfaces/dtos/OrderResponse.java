package com.example.platform.modules.ecommerce.interfaces.dtos;

import com.example.platform.modules.ecommerce.domain.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
    UUID id,
    UUID userId,
    OrderStatus status,
    BigDecimal totalAmount,
    String shippingAddress,
    String notes,
    List<OrderItemResponse> items,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    LocalDateTime paidAt,
    LocalDateTime cancelledAt,
    String cancellationReason
) {}
