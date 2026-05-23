package com.example.platform.modules.scheduling.interfaces.dtos;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateScheduleRequest(
    @NotBlank String title,
    String description,
    @NotNull UUID professionalId,
    @NotNull @Future LocalDateTime startTime,
    @NotNull @Future LocalDateTime endTime,
    String notes
) {}
