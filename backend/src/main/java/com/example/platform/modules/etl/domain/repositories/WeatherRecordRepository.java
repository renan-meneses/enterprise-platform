package com.example.platform.modules.etl.domain.repositories;

import com.example.platform.modules.etl.domain.entities.WeatherRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WeatherRecordRepository extends JpaRepository<WeatherRecord, UUID> {
}
