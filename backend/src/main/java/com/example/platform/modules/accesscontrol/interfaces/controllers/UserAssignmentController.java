package com.example.platform.modules.accesscontrol.interfaces.controllers;

import com.example.platform.modules.accesscontrol.application.services.RoleAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/users/{userId}")
@RequiredArgsConstructor
public class UserAssignmentController {

    private final RoleAssignmentService roleAssignmentService;

    @PostMapping("/roles/{roleCode}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_ASSIGN')")
    public ResponseEntity<Void> assignRole(@PathVariable UUID userId, @PathVariable String roleCode) {
        roleAssignmentService.assignRoleToUser(userId, roleCode);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/roles/{roleCode}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_ASSIGN')")
    public ResponseEntity<Void> removeRole(@PathVariable UUID userId, @PathVariable String roleCode) {
        roleAssignmentService.removeRoleFromUser(userId, roleCode);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/permissions/{permissionCode}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_ASSIGN')")
    public ResponseEntity<Void> assignPermission(@PathVariable UUID userId, @PathVariable String permissionCode) {
        roleAssignmentService.assignPermissionToUser(userId, permissionCode);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/permissions/{permissionCode}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_ASSIGN')")
    public ResponseEntity<Void> removePermission(@PathVariable UUID userId, @PathVariable String permissionCode) {
        roleAssignmentService.removePermissionFromUser(userId, permissionCode);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/modules/{moduleCode}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_ASSIGN')")
    public ResponseEntity<Void> assignModule(@PathVariable UUID userId, @PathVariable String moduleCode) {
        roleAssignmentService.assignModuleToUser(userId, moduleCode);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/modules/{moduleCode}")
    @PreAuthorize("hasRole('ADMIN') or hasAuthority('USER_ASSIGN')")
    public ResponseEntity<Void> removeModule(@PathVariable UUID userId, @PathVariable String moduleCode) {
        roleAssignmentService.removeModuleFromUser(userId, moduleCode);
        return ResponseEntity.noContent().build();
    }
}
