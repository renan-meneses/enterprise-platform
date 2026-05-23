package com.example.platform.modules.management.interfaces.dtos;

import java.math.BigDecimal;
import java.util.Map;

public record OrderMetricsResponse(
        long total,
        Map<String, Long> byStatus,
        BigDecimal totalRevenue,
        BigDecimal averageOrderValue
) {
}
