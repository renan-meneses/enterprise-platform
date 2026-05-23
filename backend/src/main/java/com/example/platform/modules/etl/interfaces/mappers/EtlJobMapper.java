package com.example.platform.modules.etl.interfaces.mappers;

import com.example.platform.modules.etl.domain.entities.EtlInvalidRecord;
import com.example.platform.modules.etl.domain.entities.EtlJobDefinition;
import com.example.platform.modules.etl.domain.entities.EtlJobExecution;
import com.example.platform.modules.etl.domain.entities.RawEtlPayload;
import com.example.platform.modules.etl.interfaces.dtos.*;
import org.springframework.stereotype.Component;

@Component
public class EtlJobMapper {

    public EtlJobDefinition toEntity(CreateEtlJobRequest request) {
        return EtlJobDefinition.builder()
                .name(request.name())
                .description(request.description())
                .sourceType(request.sourceType())
                .sourceUrl(request.sourceUrl())
                .cronExpression(request.cronExpression())
                .enabled(request.enabled() != null ? request.enabled() : true)
                .build();
    }

    public EtlJobDefinitionResponse toResponse(EtlJobDefinition def) {
        return new EtlJobDefinitionResponse(
                def.getId(),
                def.getName(),
                def.getDescription(),
                def.getSourceType(),
                def.getSourceUrl(),
                def.getCronExpression(),
                def.isEnabled(),
                def.getCreatedAt(),
                def.getUpdatedAt()
        );
    }

    public EtlJobExecutionResponse toResponse(EtlJobExecution exec) {
        return new EtlJobExecutionResponse(
                exec.getId(),
                exec.getJobDefinitionId(),
                exec.getJobName(),
                exec.getStatus().name(),
                exec.getStartedAt(),
                exec.getCompletedAt(),
                exec.getDurationMs(),
                exec.getRecordsProcessed(),
                exec.getRecordsFailed(),
                exec.getErrorMessage(),
                exec.getTriggeredBy(),
                exec.getRawPayloadDb(),
                exec.getCreatedAt()
        );
    }

    public EtlInvalidRecordResponse toResponse(EtlInvalidRecord record) {
        return new EtlInvalidRecordResponse(
                record.getId(),
                record.getExecutionId(),
                record.getRecordData(),
                record.getValidationErrors(),
                record.getCreatedAt()
        );
    }

    public EtlJobExecutionDetailResponse.RawEtlPayloadResponse toResponse(RawEtlPayload payload) {
        return new EtlJobExecutionDetailResponse.RawEtlPayloadResponse(
                payload.getId(),
                payload.getJobExecutionId(),
                payload.getJobName(),
                payload.getSourceType(),
                payload.getRawData(),
                payload.getReceivedAt() != null ? payload.getReceivedAt().toString() : null
        );
    }
}
