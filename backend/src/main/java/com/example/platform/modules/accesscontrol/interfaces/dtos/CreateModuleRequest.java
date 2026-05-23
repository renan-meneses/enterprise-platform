package com.example.platform.modules.accesscontrol.interfaces.dtos;

import jakarta.validation.constraints.NotBlank;

public record CreateModuleRequest(
        @NotBlank String code,
        String name,
        String description
) {}
