package com.example.platform.modules.management.interfaces.dtos;

public record EtlMetricsResponse(
        int totalJobs,
        long completed,
        long failed,
        long running
) {
}
