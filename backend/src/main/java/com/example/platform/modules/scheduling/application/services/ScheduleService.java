package com.example.platform.modules.scheduling.application.services;

import com.example.platform.modules.scheduling.application.commands.CancelScheduleCommand;
import com.example.platform.modules.scheduling.application.commands.CreateScheduleCommand;
import com.example.platform.modules.scheduling.application.commands.UpdateScheduleCommand;
import com.example.platform.modules.scheduling.application.events.ScheduleCancelledEvent;
import com.example.platform.modules.scheduling.application.events.ScheduleCreatedEvent;
import com.example.platform.modules.scheduling.application.events.ScheduleSlotReleasedEvent;
import com.example.platform.modules.scheduling.application.events.ScheduleUpdatedEvent;
import com.example.platform.modules.scheduling.application.events.WaitingQueueUpdatedEvent;
import com.example.platform.modules.scheduling.domain.entities.Schedule;
import com.example.platform.modules.scheduling.domain.entities.ScheduleResource;
import com.example.platform.modules.scheduling.domain.entities.WaitingQueueEntry;
import com.example.platform.modules.scheduling.domain.enums.ScheduleStatus;
import com.example.platform.modules.scheduling.domain.enums.WaitingQueueStatus;
import com.example.platform.modules.scheduling.domain.exceptions.InvalidScheduleStatusException;
import com.example.platform.modules.scheduling.domain.exceptions.ScheduleConflictException;
import com.example.platform.modules.scheduling.domain.repositories.ScheduleRepository;
import com.example.platform.modules.scheduling.domain.repositories.ScheduleResourceRepository;
import com.example.platform.modules.scheduling.domain.repositories.WaitingQueueRepository;
import com.example.platform.shared.messaging.EventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final ScheduleResourceRepository scheduleResourceRepository;
    private final WaitingQueueRepository waitingQueueRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final EventPublisher eventPublisher;

    public Schedule createSchedule(CreateScheduleCommand cmd, UUID userId) {
        validateBusinessHours(cmd.startTime(), cmd.endTime());
        validateNoConflict(cmd.professionalId(), cmd.startTime(), cmd.endTime(), null);

        Schedule schedule = Schedule.builder()
                .title(cmd.title())
                .description(cmd.description())
                .userId(userId)
                .professionalId(cmd.professionalId())
                .startTime(cmd.startTime())
                .endTime(cmd.endTime())
                .status(ScheduleStatus.SCHEDULED)
                .notes(cmd.notes())
                .build();

        schedule = scheduleRepository.save(schedule);

        eventPublisher.publish(new ScheduleCreatedEvent(schedule.getId(), schedule.getProfessionalId(), schedule.getTitle()));
        messagingTemplate.convertAndSend("/topic/schedules", schedule);
        messagingTemplate.convertAndSend("/topic/schedules/" + schedule.getProfessionalId(), schedule);

        return schedule;
    }

    public Schedule updateSchedule(UUID id, UpdateScheduleCommand cmd) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found with id: " + id));

        String previousStatus = schedule.getStatus().name();

        if (schedule.getStatus() == ScheduleStatus.CANCELLED ||
            schedule.getStatus() == ScheduleStatus.COMPLETED ||
            schedule.getStatus() == ScheduleStatus.NO_SHOW) {
            throw new InvalidScheduleStatusException("Cannot update schedule with status: " + schedule.getStatus());
        }

        validateBusinessHours(cmd.startTime(), cmd.endTime());
        validateNoConflict(schedule.getProfessionalId(), cmd.startTime(), cmd.endTime(), id);

        schedule.setTitle(cmd.title());
        schedule.setDescription(cmd.description());
        schedule.setStartTime(cmd.startTime());
        schedule.setEndTime(cmd.endTime());
        schedule.setNotes(cmd.notes());

        schedule = scheduleRepository.save(schedule);

        eventPublisher.publish(new ScheduleUpdatedEvent(schedule.getId(), previousStatus, schedule.getStatus().name()));
        messagingTemplate.convertAndSend("/topic/schedules", schedule);
        messagingTemplate.convertAndSend("/topic/schedules/" + schedule.getProfessionalId(), schedule);

        return schedule;
    }

    public Schedule cancelSchedule(UUID id, CancelScheduleCommand cmd) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found with id: " + id));

        if (schedule.getStatus() == ScheduleStatus.CANCELLED) {
            throw new InvalidScheduleStatusException("Schedule is already cancelled");
        }

        schedule.setStatus(ScheduleStatus.CANCELLED);
        schedule.setCancelledAt(LocalDateTime.now());
        schedule.setCancellationReason(cmd.reason());

        schedule = scheduleRepository.save(schedule);

        eventPublisher.publish(new ScheduleCancelledEvent(schedule.getId(), schedule.getProfessionalId(), cmd.reason()));

        ScheduleSlotReleasedEvent slotEvent = new ScheduleSlotReleasedEvent(
                schedule.getProfessionalId(), schedule.getStartTime(), schedule.getEndTime());
        eventPublisher.publish(slotEvent);

        messagingTemplate.convertAndSend("/topic/schedules", schedule);
        messagingTemplate.convertAndSend("/topic/schedules/" + schedule.getProfessionalId(), schedule);

        notifyNextInQueue(schedule.getProfessionalId(), schedule.getStartTime(), schedule.getEndTime());

        return schedule;
    }

    @Transactional(readOnly = true)
    public List<Schedule> listUserSchedules(UUID userId) {
        return scheduleRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Schedule> listProfessionalSchedules(UUID professionalId) {
        return scheduleRepository.findByProfessionalId(professionalId);
    }

    @Transactional(readOnly = true)
    public Schedule getScheduleById(UUID id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found with id: " + id));
    }

    public Schedule confirmSchedule(UUID id) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found with id: " + id));

        if (schedule.getStatus() != ScheduleStatus.SCHEDULED) {
            throw new InvalidScheduleStatusException("Cannot confirm schedule with status: " + schedule.getStatus());
        }

        String previousStatus = schedule.getStatus().name();
        schedule.setStatus(ScheduleStatus.CONFIRMED);
        schedule = scheduleRepository.save(schedule);

        eventPublisher.publish(new ScheduleUpdatedEvent(schedule.getId(), previousStatus, schedule.getStatus().name()));
        messagingTemplate.convertAndSend("/topic/schedules", schedule);
        messagingTemplate.convertAndSend("/topic/schedules/" + schedule.getProfessionalId(), schedule);

        return schedule;
    }

    public Schedule markInProgress(UUID id) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found with id: " + id));

        if (schedule.getStatus() != ScheduleStatus.CONFIRMED) {
            throw new InvalidScheduleStatusException("Cannot mark in progress schedule with status: " + schedule.getStatus());
        }

        String previousStatus = schedule.getStatus().name();
        schedule.setStatus(ScheduleStatus.IN_PROGRESS);
        schedule = scheduleRepository.save(schedule);

        eventPublisher.publish(new ScheduleUpdatedEvent(schedule.getId(), previousStatus, schedule.getStatus().name()));
        messagingTemplate.convertAndSend("/topic/schedules", schedule);
        messagingTemplate.convertAndSend("/topic/schedules/" + schedule.getProfessionalId(), schedule);

        return schedule;
    }

    public Schedule markCompleted(UUID id) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found with id: " + id));

        if (schedule.getStatus() != ScheduleStatus.IN_PROGRESS) {
            throw new InvalidScheduleStatusException("Cannot complete schedule with status: " + schedule.getStatus());
        }

        String previousStatus = schedule.getStatus().name();
        schedule.setStatus(ScheduleStatus.COMPLETED);
        schedule = scheduleRepository.save(schedule);

        eventPublisher.publish(new ScheduleUpdatedEvent(schedule.getId(), previousStatus, schedule.getStatus().name()));
        messagingTemplate.convertAndSend("/topic/schedules", schedule);
        messagingTemplate.convertAndSend("/topic/schedules/" + schedule.getProfessionalId(), schedule);

        return schedule;
    }

    public Schedule markNoShow(UUID id) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found with id: " + id));

        if (schedule.getStatus() != ScheduleStatus.CONFIRMED && schedule.getStatus() != ScheduleStatus.SCHEDULED) {
            throw new InvalidScheduleStatusException("Cannot mark no-show schedule with status: " + schedule.getStatus());
        }

        String previousStatus = schedule.getStatus().name();
        schedule.setStatus(ScheduleStatus.NO_SHOW);
        schedule = scheduleRepository.save(schedule);

        eventPublisher.publish(new ScheduleUpdatedEvent(schedule.getId(), previousStatus, schedule.getStatus().name()));
        messagingTemplate.convertAndSend("/topic/schedules", schedule);
        messagingTemplate.convertAndSend("/topic/schedules/" + schedule.getProfessionalId(), schedule);

        return schedule;
    }

    public void validateBusinessHours(LocalDateTime start, LocalDateTime end) {
        if (start.isAfter(end) || start.equals(end)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        DayOfWeek startDay = start.getDayOfWeek();
        DayOfWeek endDay = end.getDayOfWeek();

        if (startDay == DayOfWeek.SATURDAY || startDay == DayOfWeek.SUNDAY ||
            endDay == DayOfWeek.SATURDAY || endDay == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("Scheduling is not available on weekends");
        }

        LocalTime startTime = start.toLocalTime();
        LocalTime endTime = end.toLocalTime();
        LocalTime businessStart = LocalTime.of(8, 0);
        LocalTime businessEnd = LocalTime.of(18, 0);

        if (startTime.isBefore(businessStart) || endTime.isAfter(businessEnd)) {
            throw new IllegalArgumentException("Scheduling is only available between 08:00 and 18:00");
        }
    }

    public void validateNoConflict(UUID professionalId, LocalDateTime start, LocalDateTime end, UUID excludeId) {
        List<Schedule> existingSchedules = scheduleRepository.findByProfessionalIdAndStartTimeBetween(
                professionalId, start, end);

        for (Schedule existing : existingSchedules) {
            if (excludeId != null && existing.getId().equals(excludeId)) {
                continue;
            }
            if (existing.getStatus() == ScheduleStatus.CANCELLED) {
                continue;
            }
            if (start.isBefore(existing.getEndTime()) && end.isAfter(existing.getStartTime())) {
                throw new ScheduleConflictException("Schedule conflicts with existing schedule from "
                        + existing.getStartTime() + " to " + existing.getEndTime());
            }
        }
    }

    public void notifyNextInQueue(UUID professionalId, LocalDateTime slotStart, LocalDateTime slotEnd) {
        WaitingQueueEntry next = waitingQueueRepository
                .findFirstByProfessionalIdAndStatusOrderByPositionAsc(professionalId, WaitingQueueStatus.WAITING)
                .orElse(null);

        if (next == null) {
            return;
        }

        next.setStatus(WaitingQueueStatus.NOTIFIED);
        next.setNotes("Notified about available slot: " + slotStart + " - " + slotEnd);
        waitingQueueRepository.save(next);

        List<WaitingQueueEntry> queue = waitingQueueRepository.findByProfessionalIdOrderByPositionAsc(professionalId);
        long waitingCount = queue.stream().filter(e -> e.getStatus() == WaitingQueueStatus.WAITING).count();

        eventPublisher.publish(new WaitingQueueUpdatedEvent(professionalId, (int) waitingCount));
        messagingTemplate.convertAndSend("/topic/queue/" + professionalId, next);
    }
}
