package com.example.platform.modules.etl.interfaces.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

public record EtlJobExecutionResponse(
        UUID id,
        UUID jobDefinitionId,
        String jobName,
        String status,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        Long durationMs,
        int recordsProcessed,
        int recordsFailed,
        String errorMessage,
        String triggeredBy,
        String rawPayloadDb,
        LocalDateTime createdAt
) {}
