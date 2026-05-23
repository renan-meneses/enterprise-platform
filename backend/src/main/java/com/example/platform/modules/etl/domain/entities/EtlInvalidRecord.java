package com.example.platform.modules.etl.domain.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "etl_invalid_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EtlInvalidRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID executionId;

    @Column(length = 4000)
    private String recordData;

    private String validationErrors;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
