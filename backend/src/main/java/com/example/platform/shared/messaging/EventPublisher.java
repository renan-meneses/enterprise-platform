package com.example.platform.shared.messaging;

public interface EventPublisher {
    void publish(String routingKey, DomainEvent event);

    default void publish(DomainEvent event) {
        String routingKey = resolveRoutingKey(event);
        publish(routingKey, event);
    }

    private String resolveRoutingKey(DomainEvent event) {
        String name = event.getClass().getSimpleName();
        if (name.startsWith("User") || name.startsWith("Module") || name.startsWith("Permission")
                || name.startsWith("AccessRule")) return "user." + name;
        if (name.startsWith("Schedule") || name.startsWith("Waiting")) return "schedule." + name;
        if (name.startsWith("Product") || name.startsWith("Stock") || name.startsWith("Order")
                || name.startsWith("Payment")) return "ecommerce." + name;
        if (name.startsWith("EtlJob")) return "etl." + name;
        if (name.startsWith("Notification")) return "notification." + name;
        return "audit." + name;
    }
}
