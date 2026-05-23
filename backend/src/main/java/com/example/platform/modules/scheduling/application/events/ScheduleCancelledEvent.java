package com.example.platform.modules.scheduling.application.events;

import com.example.platform.shared.messaging.DomainEvent;

import java.util.UUID;

public class ScheduleCancelledEvent extends DomainEvent {
    private final UUID scheduleId;
    private final UUID professionalId;
    private final String reason;

    public ScheduleCancelledEvent(UUID scheduleId, UUID professionalId, String reason) {
        this.scheduleId = scheduleId;
        this.professionalId = professionalId;
        this.reason = reason;
    }

    public UUID getScheduleId() { return scheduleId; }
    public UUID getProfessionalId() { return professionalId; }
    public String getReason() { return reason; }
}
