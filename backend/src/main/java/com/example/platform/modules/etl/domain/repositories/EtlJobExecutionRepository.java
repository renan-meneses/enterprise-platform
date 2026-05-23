package com.example.platform.modules.etl.domain.repositories;

import com.example.platform.modules.etl.domain.entities.EtlJobExecution;
import com.example.platform.modules.etl.domain.enums.EtlJobStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EtlJobExecutionRepository extends JpaRepository<EtlJobExecution, UUID> {
    List<EtlJobExecution> findByJobDefinitionIdOrderByStartedAtDesc(UUID jobDefinitionId);
    List<EtlJobExecution> findByStatus(EtlJobStatus status);
    List<EtlJobExecution> findAllByOrderByStartedAtDesc();
}
