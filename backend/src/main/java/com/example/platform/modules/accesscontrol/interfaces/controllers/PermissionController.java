package com.example.platform.modules.accesscontrol.interfaces.controllers;

import com.example.platform.modules.accesscontrol.application.services.PermissionService;
import com.example.platform.modules.accesscontrol.interfaces.dtos.CreatePermissionRequest;
import com.example.platform.modules.accesscontrol.interfaces.dtos.PermissionResponse;
import com.example.platform.modules.accesscontrol.interfaces.dtos.UpdatePermissionRequest;
import com.example.platform.modules.accesscontrol.interfaces.mappers.PermissionMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;
    private final PermissionMapper mapper;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<PermissionResponse> create(@Valid @RequestBody CreatePermissionRequest request) {
        var entity = mapper.toEntity(request);
        var saved = permissionService.create(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(saved));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<List<PermissionResponse>> list() {
        var permissions = permissionService.list();
        var response = permissions.stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<PermissionResponse> getById(@PathVariable UUID id) {
        var permission = permissionService.getById(id);
        return ResponseEntity.ok(mapper.toResponse(permission));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<PermissionResponse> update(@PathVariable UUID id, @Valid @RequestBody UpdatePermissionRequest request) {
        var entity = mapper.toEntity(request);
        var updated = permissionService.update(id, entity);
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

    @PatchMapping("/{id}/enable")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<Void> enable(@PathVariable UUID id) {
        permissionService.enable(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/disable")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<Void> disable(@PathVariable UUID id) {
        permissionService.disable(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('MODULE_MANAGE')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        permissionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
