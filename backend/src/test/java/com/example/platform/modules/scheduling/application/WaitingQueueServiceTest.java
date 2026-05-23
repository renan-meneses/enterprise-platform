package com.example.platform.modules.scheduling.application;

import com.example.platform.modules.scheduling.application.services.WaitingQueueService;
import com.example.platform.modules.scheduling.domain.entities.WaitingQueueEntry;
import com.example.platform.modules.scheduling.domain.enums.WaitingQueueStatus;
import com.example.platform.modules.scheduling.domain.repositories.WaitingQueueRepository;
import com.example.platform.shared.messaging.EventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WaitingQueueServiceTest {

    @Mock
    private WaitingQueueRepository waitingQueueRepository;
    @Mock
    private SimpMessagingTemplate messagingTemplate;
    @Mock
    private EventPublisher eventPublisher;

    private WaitingQueueService waitingQueueService;

    private UUID userId;
    private UUID professionalId;

    @BeforeEach
    void setUp() {
        waitingQueueService = new WaitingQueueService(waitingQueueRepository, messagingTemplate, eventPublisher);
        userId = UUID.randomUUID();
        professionalId = UUID.randomUUID();
    }

    @Test
    @DisplayName("addToQueue adds entry with correct position")
    void addToQueue_addsEntryWithCorrectPosition() {
        WaitingQueueEntry existing = WaitingQueueEntry.builder()
                .id(UUID.randomUUID())
                .userId(UUID.randomUUID())
                .professionalId(professionalId)
                .position(1)
                .status(WaitingQueueStatus.WAITING)
                .build();
        when(waitingQueueRepository.findByProfessionalIdOrderByPositionAsc(professionalId))
                .thenReturn(List.of(existing));
        when(waitingQueueRepository.save(any(WaitingQueueEntry.class))).thenAnswer(inv -> {
            WaitingQueueEntry e = inv.getArgument(0);
            e.setId(UUID.randomUUID());
            return e;
        });
        when(waitingQueueRepository.findByProfessionalIdOrderByPositionAsc(professionalId))
                .thenReturn(List.of(existing));

        LocalDateTime start = LocalDateTime.of(2026, 6, 1, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 6, 1, 11, 0);

        WaitingQueueEntry result = waitingQueueService.addToQueue(userId, professionalId, start, end, "Please notify me");

        ArgumentCaptor<WaitingQueueEntry> captor = ArgumentCaptor.forClass(WaitingQueueEntry.class);
        verify(waitingQueueRepository).save(captor.capture());
        assertThat(captor.getValue().getPosition()).isEqualTo(2);
        assertThat(captor.getValue().getUserId()).isEqualTo(userId);
        assertThat(captor.getValue().getProfessionalId()).isEqualTo(professionalId);
        assertThat(captor.getValue().getStatus()).isEqualTo(WaitingQueueStatus.WAITING);
    }

    @Test
    @DisplayName("removeFromQueue removes entry")
    void removeFromQueue_removesEntry() {
        UUID entryId = UUID.randomUUID();
        waitingQueueService.removeFromQueue(entryId);
        verify(waitingQueueRepository).deleteById(entryId);
    }

    @Test
    @DisplayName("getQueueForProfessional returns correct queue")
    void getQueueForProfessional_returnsCorrectQueue() {
        List<WaitingQueueEntry> queue = List.of(
                WaitingQueueEntry.builder()
                        .id(UUID.randomUUID())
                        .userId(userId)
                        .professionalId(professionalId)
                        .position(1)
                        .status(WaitingQueueStatus.WAITING)
                        .build()
        );
        when(waitingQueueRepository.findByProfessionalIdOrderByPositionAsc(professionalId)).thenReturn(queue);

        List<WaitingQueueEntry> result = waitingQueueService.getQueueForProfessional(professionalId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getProfessionalId()).isEqualTo(professionalId);
        assertThat(result.get(0).getPosition()).isEqualTo(1);
    }
}
