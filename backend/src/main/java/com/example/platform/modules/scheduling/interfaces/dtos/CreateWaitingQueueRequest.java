package com.example.platform.modules.scheduling.interfaces.dtos;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateWaitingQueueRequest(
    @NotNull UUID professionalId,
    @NotNull LocalDateTime preferredStartTime,
    @NotNull LocalDateTime preferredEndTime,
    String notes
) {}
