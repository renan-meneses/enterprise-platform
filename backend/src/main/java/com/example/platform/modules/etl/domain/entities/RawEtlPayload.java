package com.example.platform.modules.etl.domain.entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "etl_raw_payloads")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RawEtlPayload {

    @Id
    private String id;

    private String jobExecutionId;

    private String jobName;

    private String sourceType;

    private String rawData;

    private Instant receivedAt;
}
