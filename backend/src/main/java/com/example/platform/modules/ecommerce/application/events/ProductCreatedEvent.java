package com.example.platform.modules.ecommerce.application.events;

import lombok.Getter;

import java.util.UUID;

@Getter
public class ProductCreatedEvent extends DomainEvent {
    private final UUID productId;
    private final String name;
    private final String sku;

    public ProductCreatedEvent(UUID productId, String name, String sku) {
        this.productId = productId;
        this.name = name;
        this.sku = sku;
    }
}
