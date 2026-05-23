package com.example.platform.modules.ecommerce.application.events;

import lombok.Getter;

import java.util.UUID;

@Getter
public class PaymentRejectedEvent extends DomainEvent {
    private final UUID paymentId;
    private final UUID orderId;
    private final String reason;

    public PaymentRejectedEvent(UUID paymentId, UUID orderId, String reason) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.reason = reason;
    }
}
