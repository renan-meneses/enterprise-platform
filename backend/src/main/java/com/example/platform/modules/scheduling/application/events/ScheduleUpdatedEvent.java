package com.example.platform.modules.scheduling.application.events;

import com.example.platform.shared.messaging.DomainEvent;

import java.util.UUID;

public class ScheduleUpdatedEvent extends DomainEvent {
    private final UUID scheduleId;
    private final String previousStatus;
    private final String newStatus;

    public ScheduleUpdatedEvent(UUID scheduleId, String previousStatus, String newStatus) {
        this.scheduleId = scheduleId;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
    }

    public UUID getScheduleId() { return scheduleId; }
    public String getPreviousStatus() { return previousStatus; }
    public String getNewStatus() { return newStatus; }
}
