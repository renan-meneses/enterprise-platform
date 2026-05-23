package com.example.platform.modules.accesscontrol.interfaces.controllers;

import com.example.platform.modules.accesscontrol.application.services.AccessRuleService;
import com.example.platform.modules.accesscontrol.interfaces.dtos.AccessRuleResponse;
import com.example.platform.modules.accesscontrol.interfaces.dtos.CreateAccessRuleRequest;
import com.example.platform.modules.accesscontrol.interfaces.dtos.UpdateAccessRuleRequest;
import com.example.platform.modules.accesscontrol.interfaces.mappers.AccessRuleMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/access-rules")
@RequiredArgsConstructor
public class AccessRuleController {

    private final AccessRuleService accessRuleService;
    private final AccessRuleMapper mapper;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<AccessRuleResponse> create(@Valid @RequestBody CreateAccessRuleRequest request) {
        var entity = mapper.toEntity(request);
        var saved = accessRuleService.create(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(saved));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<List<AccessRuleResponse>> list() {
        var rules = accessRuleService.list();
        var response = rules.stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<AccessRuleResponse> getById(@PathVariable UUID id) {
        var rule = accessRuleService.getById(id);
        return ResponseEntity.ok(mapper.toResponse(rule));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<AccessRuleResponse> update(@PathVariable UUID id, @Valid @RequestBody UpdateAccessRuleRequest request) {
        var entity = mapper.toEntity(request);
        var updated = accessRuleService.update(id, entity);
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

    @PatchMapping("/{id}/enable")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<Void> enable(@PathVariable UUID id) {
        accessRuleService.enable(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/disable")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<Void> disable(@PathVariable UUID id) {
        accessRuleService.disable(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        accessRuleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
