package com.example.platform.modules.scheduling.domain.repositories;

import com.example.platform.modules.scheduling.domain.entities.WaitingQueueEntry;
import com.example.platform.modules.scheduling.domain.enums.WaitingQueueStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WaitingQueueRepository extends JpaRepository<WaitingQueueEntry, UUID> {
    List<WaitingQueueEntry> findByProfessionalIdOrderByPositionAsc(UUID professionalId);

    Optional<WaitingQueueEntry> findFirstByProfessionalIdAndStatusOrderByPositionAsc(UUID professionalId, WaitingQueueStatus status);

    List<WaitingQueueEntry> findByStatus(WaitingQueueStatus status);
}
