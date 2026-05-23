package com.example.platform.modules.etl.domain.repositories;

import com.example.platform.modules.etl.domain.entities.ExternalProductRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ExternalProductRecordRepository extends JpaRepository<ExternalProductRecord, UUID> {
}
