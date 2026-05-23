package com.example.platform.modules.etl.application.events;

import com.example.platform.shared.messaging.DomainEvent;

import java.util.UUID;

public class EtlJobStartedEvent extends DomainEvent {

    private final UUID jobExecutionId;
    private final String jobName;

    public EtlJobStartedEvent(UUID jobExecutionId, String jobName) {
        this.jobExecutionId = jobExecutionId;
        this.jobName = jobName;
    }

    public UUID getJobExecutionId() {
        return jobExecutionId;
    }

    public String getJobName() {
        return jobName;
    }
}
