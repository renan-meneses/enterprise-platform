package com.example.platform.modules.ecommerce.application.events;

import lombok.Getter;

import java.util.UUID;

@Getter
public class PaymentApprovedEvent extends DomainEvent {
    private final UUID paymentId;
    private final UUID orderId;
    private final UUID userId;

    public PaymentApprovedEvent(UUID paymentId, UUID orderId, UUID userId) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.userId = userId;
    }
}
