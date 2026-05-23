package com.example.platform.modules.ecommerce.application.events;

import lombok.Getter;

import java.util.UUID;

@Getter
public class OrderCancelledEvent extends DomainEvent {
    private final UUID orderId;
    private final UUID userId;
    private final String reason;

    public OrderCancelledEvent(UUID orderId, UUID userId, String reason) {
        this.orderId = orderId;
        this.userId = userId;
        this.reason = reason;
    }
}
