package com.example.platform.modules.scheduling.interfaces.controllers;

import com.example.platform.modules.scheduling.application.services.WaitingQueueService;
import com.example.platform.modules.scheduling.domain.entities.WaitingQueueEntry;
import com.example.platform.modules.scheduling.interfaces.dtos.CreateWaitingQueueRequest;
import com.example.platform.modules.scheduling.interfaces.dtos.WaitingQueueResponse;
import com.example.platform.modules.scheduling.interfaces.mappers.WaitingQueueMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/schedules/queue")
@RequiredArgsConstructor
public class WaitingQueueController {

    private final WaitingQueueService waitingQueueService;

    @PostMapping
    public ResponseEntity<WaitingQueueResponse> addToQueue(@Valid @RequestBody CreateWaitingQueueRequest request) {
        UUID userId = getCurrentUserId();
        WaitingQueueEntry entry = waitingQueueService.addToQueue(
                userId,
                request.professionalId(),
                request.preferredStartTime(),
                request.preferredEndTime(),
                request.notes()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(WaitingQueueMapper.toResponse(entry));
    }

    @DeleteMapping("/{entryId}")
    public ResponseEntity<Void> removeFromQueue(@PathVariable UUID entryId) {
        waitingQueueService.removeFromQueue(entryId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/professional/{professionalId}")
    public ResponseEntity<List<WaitingQueueResponse>> getQueueForProfessional(@PathVariable UUID professionalId) {
        List<WaitingQueueEntry> queue = waitingQueueService.getQueueForProfessional(professionalId);
        return ResponseEntity.ok(WaitingQueueMapper.toResponseList(queue));
    }

    private UUID getCurrentUserId() {
        Authentication authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UUID) {
            return (UUID) authentication.getPrincipal();
        }
        throw new RuntimeException("User not authenticated");
    }
}
