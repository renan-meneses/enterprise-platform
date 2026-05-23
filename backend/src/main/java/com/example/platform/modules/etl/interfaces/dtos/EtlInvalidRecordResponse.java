package com.example.platform.modules.etl.interfaces.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

public record EtlInvalidRecordResponse(
        UUID id,
        UUID executionId,
        String recordData,
        String validationErrors,
        LocalDateTime createdAt
) {}
