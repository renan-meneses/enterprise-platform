package com.example.platform.modules.ecommerce.application.events;

import lombok.Getter;

import java.util.UUID;

@Getter
public class StockUpdatedEvent extends DomainEvent {
    private final UUID productId;
    private final int quantityChange;
    private final String movementType;

    public StockUpdatedEvent(UUID productId, int quantityChange, String movementType) {
        this.productId = productId;
        this.quantityChange = quantityChange;
        this.movementType = movementType;
    }
}
