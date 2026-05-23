package com.example.platform.modules.scheduling.interfaces.controllers;

import com.example.platform.modules.scheduling.domain.entities.ScheduleResource;
import com.example.platform.modules.scheduling.domain.repositories.ScheduleResourceRepository;
import com.example.platform.modules.scheduling.interfaces.dtos.ScheduleResourceResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/schedules/resources")
@RequiredArgsConstructor
public class ScheduleResourceController {

    private final ScheduleResourceRepository scheduleResourceRepository;

    @GetMapping
    public ResponseEntity<List<ScheduleResourceResponse>> listEnabledResources() {
        List<ScheduleResource> resources = scheduleResourceRepository.findByEnabledTrue();
        List<ScheduleResourceResponse> response = resources.stream()
                .map(r -> new ScheduleResourceResponse(
                        r.getId(), r.getName(), r.getType(), r.getDescription(),
                        r.isEnabled(), r.getBusinessHourStart(), r.getBusinessHourEnd(),
                        r.getCreatedAt(), r.getUpdatedAt()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScheduleResourceResponse> getById(@PathVariable UUID id) {
        ScheduleResource resource = scheduleResourceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resource not found with id: " + id));
        ScheduleResourceResponse response = new ScheduleResourceResponse(
                resource.getId(), resource.getName(), resource.getType(), resource.getDescription(),
                resource.isEnabled(), resource.getBusinessHourStart(), resource.getBusinessHourEnd(),
                resource.getCreatedAt(), resource.getUpdatedAt());
        return ResponseEntity.ok(response);
    }
}
