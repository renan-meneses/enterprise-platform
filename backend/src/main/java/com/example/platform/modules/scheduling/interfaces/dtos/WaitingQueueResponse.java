package com.example.platform.modules.scheduling.interfaces.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

public record WaitingQueueResponse(
    UUID id,
    UUID scheduleId,
    UUID userId,
    UUID professionalId,
    LocalDateTime preferredStartTime,
    LocalDateTime preferredEndTime,
    String status,
    int position,
    String notes,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
