package com.example.platform.modules.scheduling.domain.entities;

import com.example.platform.modules.scheduling.domain.enums.WaitingQueueStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "waiting_queue")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WaitingQueueEntry {

    @Id
    private UUID id;

    private UUID scheduleId;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private UUID professionalId;

    @Column(nullable = false)
    private LocalDateTime preferredStartTime;

    @Column(nullable = false)
    private LocalDateTime preferredEndTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private WaitingQueueStatus status;

    @Column(nullable = false)
    private int position;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
