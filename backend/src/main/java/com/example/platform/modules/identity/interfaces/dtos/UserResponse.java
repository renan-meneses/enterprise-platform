package com.example.platform.modules.identity.interfaces.dtos;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String email,
        boolean enabled,
        Set<String> roles,
        Set<String> modules,
        Set<String> permissions,
        LocalDateTime createdAt
) {
}
