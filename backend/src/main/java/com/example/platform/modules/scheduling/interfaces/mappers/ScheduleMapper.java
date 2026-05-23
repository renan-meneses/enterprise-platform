package com.example.platform.modules.scheduling.interfaces.mappers;

import com.example.platform.modules.scheduling.domain.entities.Schedule;
import com.example.platform.modules.scheduling.domain.enums.ScheduleStatus;
import com.example.platform.modules.scheduling.interfaces.dtos.ScheduleResponse;

import java.util.List;
import java.util.stream.Collectors;

public class ScheduleMapper {

    public static ScheduleResponse toResponse(Schedule schedule) {
        boolean isEditable = schedule.getStatus() == ScheduleStatus.SCHEDULED
                || schedule.getStatus() == ScheduleStatus.CONFIRMED;

        return new ScheduleResponse(
                schedule.getId(),
                schedule.getTitle(),
                schedule.getDescription(),
                schedule.getUserId(),
                schedule.getProfessionalId(),
                schedule.getStartTime(),
                schedule.getEndTime(),
                schedule.getStatus().name(),
                schedule.getNotes(),
                schedule.getCreatedAt(),
                schedule.getUpdatedAt(),
                schedule.getCancelledAt(),
                schedule.getCancellationReason(),
                isEditable
        );
    }

    public static List<ScheduleResponse> toResponseList(List<Schedule> schedules) {
        return schedules.stream()
                .map(ScheduleMapper::toResponse)
                .collect(Collectors.toList());
    }
}
