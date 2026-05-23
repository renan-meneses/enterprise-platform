package com.example.platform.modules.accesscontrol.interfaces.dtos;

import jakarta.validation.constraints.NotBlank;

public record CreatePermissionRequest(
        @NotBlank String code,
        String name,
        String description,
        String moduleCode
) {}
