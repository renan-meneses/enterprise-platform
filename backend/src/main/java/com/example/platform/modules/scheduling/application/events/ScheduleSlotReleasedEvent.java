package com.example.platform.modules.scheduling.application.events;

import com.example.platform.shared.messaging.DomainEvent;

import java.time.LocalDateTime;
import java.util.UUID;

public class ScheduleSlotReleasedEvent extends DomainEvent {
    private final UUID professionalId;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;

    public ScheduleSlotReleasedEvent(UUID professionalId, LocalDateTime startTime, LocalDateTime endTime) {
        this.professionalId = professionalId;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public UUID getProfessionalId() { return professionalId; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
}
