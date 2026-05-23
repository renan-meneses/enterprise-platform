package com.example.platform.modules.scheduling.application.commands;

import java.time.LocalDateTime;

public record UpdateScheduleCommand(
    String title,
    String description,
    LocalDateTime startTime,
    LocalDateTime endTime,
    String notes
) {}
