package com.example.platform.modules.accesscontrol.interfaces.controllers;

import com.example.platform.modules.accesscontrol.application.services.ModuleService;
import com.example.platform.modules.accesscontrol.interfaces.dtos.CreateModuleRequest;
import com.example.platform.modules.accesscontrol.interfaces.dtos.ModuleResponse;
import com.example.platform.modules.accesscontrol.interfaces.dtos.UpdateModuleRequest;
import com.example.platform.modules.accesscontrol.interfaces.mappers.ModuleMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/modules")
@RequiredArgsConstructor
public class ModuleController {

    private final ModuleService moduleService;
    private final ModuleMapper mapper;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<ModuleResponse> create(@Valid @RequestBody CreateModuleRequest request) {
        var entity = mapper.toEntity(request);
        var saved = moduleService.create(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(saved));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<List<ModuleResponse>> list() {
        var modules = moduleService.list();
        var response = modules.stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<ModuleResponse> getById(@PathVariable UUID id) {
        var module = moduleService.getById(id);
        return ResponseEntity.ok(mapper.toResponse(module));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<ModuleResponse> update(@PathVariable UUID id, @Valid @RequestBody UpdateModuleRequest request) {
        var entity = mapper.toEntity(request);
        var updated = moduleService.update(id, entity);
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

    @PatchMapping("/{id}/enable")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<Void> enable(@PathVariable UUID id) {
        moduleService.enable(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/disable")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<Void> disable(@PathVariable UUID id) {
        moduleService.disable(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        moduleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
