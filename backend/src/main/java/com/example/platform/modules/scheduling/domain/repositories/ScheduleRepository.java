package com.example.platform.modules.scheduling.domain.repositories;

import com.example.platform.modules.scheduling.domain.entities.Schedule;
import com.example.platform.modules.scheduling.domain.enums.ScheduleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ScheduleRepository extends JpaRepository<Schedule, UUID> {
    List<Schedule> findByUserId(UUID userId);

    List<Schedule> findByProfessionalId(UUID professionalId);

    List<Schedule> findByProfessionalIdAndStartTimeBetween(UUID professionalId, LocalDateTime start, LocalDateTime end);

    boolean existsByProfessionalIdAndStartTimeAndStatusNot(UUID professionalId, LocalDateTime startTime, ScheduleStatus status);

    List<Schedule> findByStatus(ScheduleStatus status);

    Optional<Schedule> findByIdAndUserId(UUID id, UUID userId);
}
