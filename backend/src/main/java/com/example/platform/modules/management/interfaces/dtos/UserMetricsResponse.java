package com.example.platform.modules.management.interfaces.dtos;

public record UserMetricsResponse(
        long total,
        long active,
        long disabled,
        long newThisMonth
) {
}
