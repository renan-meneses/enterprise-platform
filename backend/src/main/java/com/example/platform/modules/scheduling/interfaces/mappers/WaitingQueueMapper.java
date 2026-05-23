package com.example.platform.modules.scheduling.interfaces.mappers;

import com.example.platform.modules.scheduling.domain.entities.WaitingQueueEntry;
import com.example.platform.modules.scheduling.interfaces.dtos.WaitingQueueResponse;

import java.util.List;
import java.util.stream.Collectors;

public class WaitingQueueMapper {

    public static WaitingQueueResponse toResponse(WaitingQueueEntry entry) {
        return new WaitingQueueResponse(
                entry.getId(),
                entry.getScheduleId(),
                entry.getUserId(),
                entry.getProfessionalId(),
                entry.getPreferredStartTime(),
                entry.getPreferredEndTime(),
                entry.getStatus().name(),
                entry.getPosition(),
                entry.getNotes(),
                entry.getCreatedAt(),
                entry.getUpdatedAt()
        );
    }

    public static List<WaitingQueueResponse> toResponseList(List<WaitingQueueEntry> entries) {
        return entries.stream()
                .map(WaitingQueueMapper::toResponse)
                .collect(Collectors.toList());
    }
}
