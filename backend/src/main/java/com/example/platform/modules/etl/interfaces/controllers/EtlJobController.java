package com.example.platform.modules.etl.interfaces.controllers;

import com.example.platform.modules.etl.application.services.EtlJobService;
import com.example.platform.modules.etl.interfaces.dtos.*;
import com.example.platform.modules.etl.interfaces.mappers.EtlJobMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/etl/jobs")
@RequiredArgsConstructor
public class EtlJobController {

    private final EtlJobService etlJobService;
    private final EtlJobMapper mapper;

    @PostMapping("/definitions")
    public ResponseEntity<EtlJobDefinitionResponse> createDefinition(@Valid @RequestBody CreateEtlJobRequest request) {
        var entity = mapper.toEntity(request);
        var saved = etlJobService.createJobDefinition(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(saved));
    }

    @GetMapping("/definitions")
    public ResponseEntity<List<EtlJobDefinitionResponse>> listDefinitions() {
        var definitions = etlJobService.listJobDefinitions();
        var response = definitions.stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/definitions/{id}")
    public ResponseEntity<EtlJobDefinitionResponse> getDefinition(@PathVariable UUID id) {
        var def = etlJobService.getJobDefinition(id);
        return ResponseEntity.ok(mapper.toResponse(def));
    }

    @PutMapping("/definitions/{id}")
    public ResponseEntity<EtlJobDefinitionResponse> updateDefinition(@PathVariable UUID id, @Valid @RequestBody CreateEtlJobRequest request) {
        var entity = mapper.toEntity(request);
        var updated = etlJobService.updateJobDefinition(id, entity);
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

    @DeleteMapping("/definitions/{id}")
    public ResponseEntity<Void> deleteDefinition(@PathVariable UUID id) {
        etlJobService.deleteJobDefinition(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/definitions/{id}/execute")
    public ResponseEntity<EtlJobExecutionResponse> executeJob(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        var triggeredBy = body.getOrDefault("triggeredBy", "MANUAL");
        var execution = etlJobService.executeJob(id, triggeredBy);
        return ResponseEntity.ok(mapper.toResponse(execution));
    }

    @GetMapping("/executions")
    public ResponseEntity<List<EtlJobExecutionResponse>> listExecutions() {
        var executions = etlJobService.getExecutionHistory(null);
        return ResponseEntity.ok(executions.stream().map(mapper::toResponse).toList());
    }

    @GetMapping("/executions/{id}")
    public ResponseEntity<EtlJobExecutionDetailResponse> getExecutionDetail(@PathVariable UUID id) {
        var detail = etlJobService.getExecutionDetail(id);
        var execution = (com.example.platform.modules.etl.domain.entities.EtlJobExecution) detail.get("execution");
        var invalidRecords = (List<com.example.platform.modules.etl.domain.entities.EtlInvalidRecord>) detail.get("invalidRecords");
        var rawPayloads = (List<com.example.platform.modules.etl.domain.entities.RawEtlPayload>) detail.get("rawPayloads");

        var response = new EtlJobExecutionDetailResponse(
                mapper.toResponse(execution),
                invalidRecords.stream().map(mapper::toResponse).toList(),
                rawPayloads.stream().map(mapper::toResponse).toList()
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/executions/{id}/cancel")
    public ResponseEntity<Void> cancelExecution(@PathVariable UUID id) {
        etlJobService.cancelJob(id);
        return ResponseEntity.noContent().build();
    }
}
