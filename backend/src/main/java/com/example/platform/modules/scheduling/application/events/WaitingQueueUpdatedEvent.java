package com.example.platform.modules.scheduling.application.events;

import com.example.platform.shared.messaging.DomainEvent;

import java.util.UUID;

public class WaitingQueueUpdatedEvent extends DomainEvent {
    private final UUID professionalId;
    private final int queueSize;

    public WaitingQueueUpdatedEvent(UUID professionalId, int queueSize) {
        this.professionalId = professionalId;
        this.queueSize = queueSize;
    }

    public UUID getProfessionalId() { return professionalId; }
    public int getQueueSize() { return queueSize; }
}
