package com.example.platform.modules.scheduling.interfaces.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

public record ScheduleResponse(
    UUID id,
    String title,
    String description,
    UUID userId,
    UUID professionalId,
    LocalDateTime startTime,
    LocalDateTime endTime,
    String status,
    String notes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    LocalDateTime cancelledAt,
    String cancellationReason,
    boolean isEditable
) {}
