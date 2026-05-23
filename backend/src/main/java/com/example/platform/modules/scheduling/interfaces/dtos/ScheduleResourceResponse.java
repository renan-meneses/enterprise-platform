package com.example.platform.modules.scheduling.interfaces.dtos;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public record ScheduleResourceResponse(
    UUID id,
    String name,
    String type,
    String description,
    boolean enabled,
    LocalTime businessHourStart,
    LocalTime businessHourEnd,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
