package com.example.platform.modules.scheduling.application.services;

import com.example.platform.modules.scheduling.application.events.WaitingQueueUpdatedEvent;
import com.example.platform.modules.scheduling.domain.entities.WaitingQueueEntry;
import com.example.platform.modules.scheduling.domain.enums.WaitingQueueStatus;
import com.example.platform.modules.scheduling.domain.repositories.WaitingQueueRepository;
import com.example.platform.shared.messaging.EventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class WaitingQueueService {

    private final WaitingQueueRepository waitingQueueRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final EventPublisher eventPublisher;

    public WaitingQueueEntry addToQueue(UUID userId, UUID professionalId,
                                         LocalDateTime preferredStart, LocalDateTime preferredEnd,
                                         String notes) {
        List<WaitingQueueEntry> queue = waitingQueueRepository.findByProfessionalIdOrderByPositionAsc(professionalId);
        int maxPosition = queue.stream()
                .mapToInt(WaitingQueueEntry::getPosition)
                .max()
                .orElse(0);

        WaitingQueueEntry entry = WaitingQueueEntry.builder()
                .userId(userId)
                .professionalId(professionalId)
                .preferredStartTime(preferredStart)
                .preferredEndTime(preferredEnd)
                .status(WaitingQueueStatus.WAITING)
                .position(maxPosition + 1)
                .notes(notes)
                .build();

        entry = waitingQueueRepository.save(entry);

        List<WaitingQueueEntry> updatedQueue = waitingQueueRepository.findByProfessionalIdOrderByPositionAsc(professionalId);
        long waitingCount = updatedQueue.stream().filter(e -> e.getStatus() == WaitingQueueStatus.WAITING).count();

        eventPublisher.publish(new WaitingQueueUpdatedEvent(professionalId, (int) waitingCount));
        messagingTemplate.convertAndSend("/topic/queue/" + professionalId, entry);

        return entry;
    }

    public void removeFromQueue(UUID entryId) {
        waitingQueueRepository.deleteById(entryId);
    }

    @Transactional(readOnly = true)
    public List<WaitingQueueEntry> getQueueForProfessional(UUID professionalId) {
        return waitingQueueRepository.findByProfessionalIdOrderByPositionAsc(professionalId);
    }

    @Transactional(readOnly = true)
    public int getQueuePosition(UUID userId, UUID professionalId) {
        List<WaitingQueueEntry> queue = waitingQueueRepository.findByProfessionalIdOrderByPositionAsc(professionalId);
        return queue.stream()
                .filter(e -> e.getUserId().equals(userId) && e.getStatus() == WaitingQueueStatus.WAITING)
                .mapToInt(WaitingQueueEntry::getPosition)
                .findFirst()
                .orElse(-1);
    }
}
