package com.example.platform.modules.etl.domain.repositories;

import com.example.platform.modules.etl.domain.entities.EtlInvalidRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EtlInvalidRecordRepository extends JpaRepository<EtlInvalidRecord, UUID> {
    List<EtlInvalidRecord> findByExecutionId(UUID executionId);
}
