package com.example.platform.modules.scheduling.application;

import com.example.platform.modules.scheduling.application.commands.CancelScheduleCommand;
import com.example.platform.modules.scheduling.application.commands.CreateScheduleCommand;
import com.example.platform.modules.scheduling.application.services.ScheduleService;
import com.example.platform.modules.scheduling.domain.entities.Schedule;
import com.example.platform.modules.scheduling.domain.entities.WaitingQueueEntry;
import com.example.platform.modules.scheduling.domain.enums.ScheduleStatus;
import com.example.platform.modules.scheduling.domain.enums.WaitingQueueStatus;
import com.example.platform.modules.scheduling.domain.exceptions.ScheduleConflictException;
import com.example.platform.modules.scheduling.domain.repositories.ScheduleRepository;
import com.example.platform.modules.scheduling.domain.repositories.ScheduleResourceRepository;
import com.example.platform.modules.scheduling.domain.repositories.WaitingQueueRepository;
import com.example.platform.shared.messaging.EventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScheduleServiceTest {

    @Mock
    private ScheduleRepository scheduleRepository;
    @Mock
    private ScheduleResourceRepository scheduleResourceRepository;
    @Mock
    private WaitingQueueRepository waitingQueueRepository;
    @Mock
    private SimpMessagingTemplate messagingTemplate;
    @Mock
    private EventPublisher eventPublisher;

    private ScheduleService scheduleService;

    private UUID userId;
    private UUID professionalId;
    private UUID scheduleId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @BeforeEach
    void setUp() {
        scheduleService = new ScheduleService(scheduleRepository, scheduleResourceRepository,
                waitingQueueRepository, messagingTemplate, eventPublisher);
        userId = UUID.randomUUID();
        professionalId = UUID.randomUUID();
        scheduleId = UUID.randomUUID();
        startTime = LocalDateTime.of(2026, 6, 1, 10, 0);
        endTime = LocalDateTime.of(2026, 6, 1, 11, 0);
    }

    @Test
    @DisplayName("createSchedule creates schedule successfully")
    void createSchedule_createsSuccessfully() {
        when(scheduleRepository.findByProfessionalIdAndStartTimeBetween(professionalId, startTime, endTime))
                .thenReturn(List.of());
        when(scheduleRepository.save(any(Schedule.class))).thenAnswer(inv -> {
            Schedule s = inv.getArgument(0);
            s.setId(scheduleId);
            return s;
        });

        CreateScheduleCommand cmd = new CreateScheduleCommand(
                "Test Appointment", "Desc", professionalId, startTime, endTime, "Notes");
        Schedule result = scheduleService.createSchedule(cmd, userId);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Test Appointment");
        assertThat(result.getStatus()).isEqualTo(ScheduleStatus.SCHEDULED);
    }

    @Test
    @DisplayName("createSchedule throws ScheduleConflictException when time conflict exists")
    void createSchedule_timeConflict_throwsScheduleConflictException() {
        Schedule existing = Schedule.builder()
                .id(UUID.randomUUID())
                .professionalId(professionalId)
                .startTime(startTime)
                .endTime(endTime)
                .status(ScheduleStatus.SCHEDULED)
                .build();
        when(scheduleRepository.findByProfessionalIdAndStartTimeBetween(professionalId, startTime, endTime))
                .thenReturn(List.of(existing));

        CreateScheduleCommand cmd = new CreateScheduleCommand(
                "Test", "Desc", professionalId, startTime, endTime, null);

        assertThatThrownBy(() -> scheduleService.createSchedule(cmd, userId))
                .isInstanceOf(ScheduleConflictException.class)
                .hasMessageContaining("conflicts with existing schedule");
    }

    @Test
    @DisplayName("cancelSchedule cancels and sends WS message")
    void cancelSchedule_cancelsAndSendsWsMessage() {
        Schedule schedule = Schedule.builder()
                .id(scheduleId)
                .professionalId(professionalId)
                .status(ScheduleStatus.SCHEDULED)
                .startTime(startTime)
                .endTime(endTime)
                .build();
        when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));
        when(scheduleRepository.save(any(Schedule.class))).thenAnswer(inv -> inv.getArgument(0));
        when(waitingQueueRepository.findFirstByProfessionalIdAndStatusOrderByPositionAsc(
                professionalId, WaitingQueueStatus.WAITING)).thenReturn(Optional.empty());

        CancelScheduleCommand cmd = new CancelScheduleCommand("No longer needed");
        Schedule result = scheduleService.cancelSchedule(scheduleId, cmd);

        assertThat(result.getStatus()).isEqualTo(ScheduleStatus.CANCELLED);
        verify(messagingTemplate).convertAndSend("/topic/schedules", schedule);
        verify(messagingTemplate).convertAndSend("/topic/schedules/" + professionalId, schedule);
    }

    @Test
    @DisplayName("cancelSchedule triggers waiting queue notification")
    void cancelSchedule_triggersWaitingQueueNotification() {
        Schedule schedule = Schedule.builder()
                .id(scheduleId)
                .professionalId(professionalId)
                .status(ScheduleStatus.SCHEDULED)
                .startTime(startTime)
                .endTime(endTime)
                .build();
        when(scheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));
        when(scheduleRepository.save(any(Schedule.class))).thenAnswer(inv -> inv.getArgument(0));

        WaitingQueueEntry nextInQueue = WaitingQueueEntry.builder()
                .id(UUID.randomUUID())
                .userId(UUID.randomUUID())
                .professionalId(professionalId)
                .status(WaitingQueueStatus.WAITING)
                .position(1)
                .build();
        when(waitingQueueRepository.findFirstByProfessionalIdAndStatusOrderByPositionAsc(
                professionalId, WaitingQueueStatus.WAITING)).thenReturn(Optional.of(nextInQueue));
        when(waitingQueueRepository.findByProfessionalIdOrderByPositionAsc(professionalId))
                .thenReturn(List.of(nextInQueue));

        CancelScheduleCommand cmd = new CancelScheduleCommand("No longer needed");
        Schedule result = scheduleService.cancelSchedule(scheduleId, cmd);

        assertThat(result.getStatus()).isEqualTo(ScheduleStatus.CANCELLED);
        verify(waitingQueueRepository).save(any());
        verify(messagingTemplate).convertAndSend("/topic/queue/" + professionalId, nextInQueue);
    }
}
