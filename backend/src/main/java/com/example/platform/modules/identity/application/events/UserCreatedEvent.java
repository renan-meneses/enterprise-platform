package com.example.platform.modules.identity.application.events;

import com.example.platform.shared.messaging.DomainEvent;

import java.util.UUID;

public class UserCreatedEvent extends DomainEvent {

    private final UUID userId;
    private final String name;
    private final String email;

    public UserCreatedEvent(UUID userId, String name, String email) {
        this.userId = userId;
        this.name = name;
        this.email = email;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
