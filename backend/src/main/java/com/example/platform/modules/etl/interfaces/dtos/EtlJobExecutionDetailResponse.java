package com.example.platform.modules.etl.interfaces.dtos;

import java.util.List;

public record EtlJobExecutionDetailResponse(
        EtlJobExecutionResponse execution,
        List<EtlInvalidRecordResponse> invalidRecords,
        List<RawEtlPayloadResponse> rawPayloads
) {

    public record RawEtlPayloadResponse(
            String id,
            String jobExecutionId,
            String jobName,
            String sourceType,
            String rawData,
            String receivedAt
    ) {}
}
