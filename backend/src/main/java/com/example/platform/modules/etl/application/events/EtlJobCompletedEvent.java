package com.example.platform.modules.etl.application.events;

import com.example.platform.shared.messaging.DomainEvent;

import java.util.UUID;

public class EtlJobCompletedEvent extends DomainEvent {

    private final UUID jobExecutionId;
    private final String jobName;
    private final String status;
    private final int recordsProcessed;

    public EtlJobCompletedEvent(UUID jobExecutionId, String jobName, String status, int recordsProcessed) {
        this.jobExecutionId = jobExecutionId;
        this.jobName = jobName;
        this.status = status;
        this.recordsProcessed = recordsProcessed;
    }

    public UUID getJobExecutionId() {
        return jobExecutionId;
    }

    public String getJobName() {
        return jobName;
    }

    public String getStatus() {
        return status;
    }

    public int getRecordsProcessed() {
        return recordsProcessed;
    }
}
