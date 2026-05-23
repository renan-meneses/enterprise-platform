package com.example.platform.modules.scheduling.interfaces.controllers;

import com.example.platform.modules.scheduling.application.commands.CancelScheduleCommand;
import com.example.platform.modules.scheduling.application.commands.CreateScheduleCommand;
import com.example.platform.modules.scheduling.application.commands.UpdateScheduleCommand;
import com.example.platform.modules.scheduling.application.services.ScheduleService;
import com.example.platform.modules.scheduling.domain.entities.Schedule;
import com.example.platform.modules.scheduling.interfaces.dtos.CreateScheduleRequest;
import com.example.platform.modules.scheduling.interfaces.dtos.ScheduleResponse;
import com.example.platform.modules.scheduling.interfaces.dtos.UpdateScheduleRequest;
import com.example.platform.modules.scheduling.interfaces.mappers.ScheduleMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @PostMapping
    public ResponseEntity<ScheduleResponse> create(@Valid @RequestBody CreateScheduleRequest request) {
        UUID userId = getCurrentUserId();
        CreateScheduleCommand cmd = new CreateScheduleCommand(
                request.title(),
                request.description(),
                request.professionalId(),
                request.startTime(),
                request.endTime(),
                request.notes()
        );
        Schedule schedule = scheduleService.createSchedule(cmd, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ScheduleMapper.toResponse(schedule));
    }

    @GetMapping
    public ResponseEntity<List<ScheduleResponse>> listCurrentUserSchedules() {
        UUID userId = getCurrentUserId();
        List<Schedule> schedules = scheduleService.listUserSchedules(userId);
        return ResponseEntity.ok(ScheduleMapper.toResponseList(schedules));
    }

    @GetMapping("/professional/{professionalId}")
    public ResponseEntity<List<ScheduleResponse>> listByProfessional(@PathVariable UUID professionalId) {
        List<Schedule> schedules = scheduleService.listProfessionalSchedules(professionalId);
        return ResponseEntity.ok(ScheduleMapper.toResponseList(schedules));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScheduleResponse> getById(@PathVariable UUID id) {
        Schedule schedule = scheduleService.getScheduleById(id);
        return ResponseEntity.ok(ScheduleMapper.toResponse(schedule));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ScheduleResponse> update(@PathVariable UUID id,
                                                    @Valid @RequestBody UpdateScheduleRequest request) {
        UpdateScheduleCommand cmd = new UpdateScheduleCommand(
                request.title(),
                request.description(),
                request.startTime(),
                request.endTime(),
                request.notes()
        );
        Schedule schedule = scheduleService.updateSchedule(id, cmd);
        return ResponseEntity.ok(ScheduleMapper.toResponse(schedule));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ScheduleResponse> cancel(@PathVariable UUID id,
                                                    @Valid @RequestBody CancelScheduleCommand request) {
        Schedule schedule = scheduleService.cancelSchedule(id, request);
        return ResponseEntity.ok(ScheduleMapper.toResponse(schedule));
    }

    @PatchMapping("/{id}/confirm")
    public ResponseEntity<ScheduleResponse> confirm(@PathVariable UUID id) {
        Schedule schedule = scheduleService.confirmSchedule(id);
        return ResponseEntity.ok(ScheduleMapper.toResponse(schedule));
    }

    @PatchMapping("/{id}/in-progress")
    public ResponseEntity<ScheduleResponse> markInProgress(@PathVariable UUID id) {
        Schedule schedule = scheduleService.markInProgress(id);
        return ResponseEntity.ok(ScheduleMapper.toResponse(schedule));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<ScheduleResponse> markCompleted(@PathVariable UUID id) {
        Schedule schedule = scheduleService.markCompleted(id);
        return ResponseEntity.ok(ScheduleMapper.toResponse(schedule));
    }

    @PatchMapping("/{id}/no-show")
    public ResponseEntity<ScheduleResponse> markNoShow(@PathVariable UUID id) {
        Schedule schedule = scheduleService.markNoShow(id);
        return ResponseEntity.ok(ScheduleMapper.toResponse(schedule));
    }

    private UUID getCurrentUserId() {
        Authentication authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UUID) {
            return (UUID) authentication.getPrincipal();
        }
        throw new RuntimeException("User not authenticated");
    }
}
