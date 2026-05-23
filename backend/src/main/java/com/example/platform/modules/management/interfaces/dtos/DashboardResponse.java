package com.example.platform.modules.management.interfaces.dtos;

public record DashboardResponse(
        long totalUsers,
        long activeUsers,
        long totalModules,
        long totalOrders,
        long totalSchedules,
        long pendingOrders,
        long todaySchedules
) {
}
