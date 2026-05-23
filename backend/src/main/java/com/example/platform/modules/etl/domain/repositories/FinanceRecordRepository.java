package com.example.platform.modules.etl.domain.repositories;

import com.example.platform.modules.etl.domain.entities.FinanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface FinanceRecordRepository extends JpaRepository<FinanceRecord, UUID> {
}
