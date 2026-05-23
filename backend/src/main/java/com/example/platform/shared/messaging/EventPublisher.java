package com.example.platform.shared.messaging;

public interface EventPublisher {
    void publish(DomainEvent event);
}
