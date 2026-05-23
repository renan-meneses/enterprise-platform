package com.example.platform.modules.etl.domain.entities;

import com.example.platform.modules.etl.domain.enums.EtlJobStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "etl_job_executions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EtlJobExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID jobDefinitionId;

    @Column(nullable = false)
    private String jobName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EtlJobStatus status;

    @Column(nullable = false)
    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private Long durationMs;

    @Builder.Default
    private int recordsProcessed = 0;

    @Builder.Default
    private int recordsFailed = 0;

    @Column(length = 2000)
    private String errorMessage;

    @Column(nullable = false)
    private String triggeredBy;

    @Column(nullable = false)
    private String rawPayloadDb;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
