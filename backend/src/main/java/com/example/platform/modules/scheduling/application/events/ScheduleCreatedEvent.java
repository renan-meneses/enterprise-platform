package com.example.platform.modules.scheduling.application.events;

import com.example.platform.shared.messaging.DomainEvent;

import java.util.UUID;

public class ScheduleCreatedEvent extends DomainEvent {
    private final UUID scheduleId;
    private final UUID professionalId;
    private final String title;

    public ScheduleCreatedEvent(UUID scheduleId, UUID professionalId, String title) {
        this.scheduleId = scheduleId;
        this.professionalId = professionalId;
        this.title = title;
    }

    public UUID getScheduleId() { return scheduleId; }
    public UUID getProfessionalId() { return professionalId; }
    public String getTitle() { return title; }
}
