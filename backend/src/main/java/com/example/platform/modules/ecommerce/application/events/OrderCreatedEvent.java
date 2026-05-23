package com.example.platform.modules.ecommerce.application.events;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
public class OrderCreatedEvent extends DomainEvent {
    private final UUID orderId;
    private final UUID userId;
    private final BigDecimal total;

    public OrderCreatedEvent(UUID orderId, UUID userId, BigDecimal total) {
        this.orderId = orderId;
        this.userId = userId;
        this.total = total;
    }
}
