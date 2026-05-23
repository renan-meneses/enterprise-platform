package com.example.platform.modules.etl.interfaces.dtos;

import jakarta.validation.constraints.NotBlank;

public record CreateEtlJobRequest(
        @NotBlank String name,
        String description,
        @NotBlank String sourceType,
        @NotBlank String sourceUrl,
        String cronExpression,
        Boolean enabled
) {}
