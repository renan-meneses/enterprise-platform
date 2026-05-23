package com.example.platform.modules.identity.interfaces.controllers;

import com.example.platform.modules.identity.application.commands.ChangePasswordCommand;
import com.example.platform.modules.identity.application.commands.CreateUserCommand;
import com.example.platform.modules.identity.application.commands.UpdateUserCommand;
import com.example.platform.modules.identity.application.services.UserService;
import com.example.platform.modules.identity.interfaces.dtos.ChangePasswordRequest;
import com.example.platform.modules.identity.interfaces.dtos.CreateUserRequest;
import com.example.platform.modules.identity.interfaces.dtos.UpdateUserRequest;
import com.example.platform.modules.identity.interfaces.dtos.UserResponse;
import com.example.platform.modules.identity.interfaces.mappers.UserMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/api/admin/users")
public class UserManagementController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UserManagementController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        CreateUserCommand cmd = new CreateUserCommand(request.name(), request.email(), request.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(userMapper.toResponse(userService.createUser(cmd)));
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> listUsers() {
        return ResponseEntity.ok(userService.listUsers().stream().map(userMapper::toResponse).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(userMapper.toResponse(userService.getUserById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable UUID id, @Valid @RequestBody UpdateUserRequest request) {
        UpdateUserCommand cmd = new UpdateUserCommand(request.name(), request.email());
        return ResponseEntity.ok(userMapper.toResponse(userService.updateUser(id, cmd)));
    }

    @PatchMapping("/{id}/disable")
    public ResponseEntity<UserResponse> disableUser(@PathVariable UUID id) {
        return ResponseEntity.ok(userMapper.toResponse(userService.disableUser(id)));
    }

    @PatchMapping("/{id}/enable")
    public ResponseEntity<UserResponse> enableUser(@PathVariable UUID id) {
        return ResponseEntity.ok(userMapper.toResponse(userService.enableUser(id)));
    }

    @PostMapping("/{id}/change-password")
    public ResponseEntity<Void> changePassword(@PathVariable UUID id, @Valid @RequestBody ChangePasswordRequest request) {
        ChangePasswordCommand cmd = new ChangePasswordCommand(request.currentPassword(), request.newPassword());
        userService.changePassword(id, cmd);
        return ResponseEntity.noContent().build();
    }
}
