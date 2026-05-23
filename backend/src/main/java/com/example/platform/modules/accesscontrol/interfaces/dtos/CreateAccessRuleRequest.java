package com.example.platform.modules.accesscontrol.interfaces.dtos;

import jakarta.validation.constraints.NotBlank;

public record CreateAccessRuleRequest(
        @NotBlank String moduleCode,
        @NotBlank String resource,
        @NotBlank String action,
        String requiredPermission
) {}
