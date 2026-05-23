package com.example.platform.modules.management.interfaces.dtos;

import java.util.Map;

public record ScheduleMetricsResponse(
        long total,
        Map<String, Long> byStatus,
        long todayCount,
        long thisWeekCount
) {
}
