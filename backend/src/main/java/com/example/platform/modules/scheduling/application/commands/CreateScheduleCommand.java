package com.example.platform.modules.scheduling.application.commands;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateScheduleCommand(
    String title,
    String description,
    UUID professionalId,
    LocalDateTime startTime,
    LocalDateTime endTime,
    String notes
) {}
