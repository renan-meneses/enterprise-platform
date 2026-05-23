package com.example.platform.modules.etl.domain.repositories;

import com.example.platform.modules.etl.domain.entities.HolidayRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface HolidayRecordRepository extends JpaRepository<HolidayRecord, UUID> {
}
