package com.example.platform.modules.ecommerce.interfaces.dtos;

import com.example.platform.modules.ecommerce.domain.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PaymentResponse(
    UUID id,
    UUID orderId,
    BigDecimal amount,
    PaymentStatus status,
    String paymentMethod,
    String transactionId,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
