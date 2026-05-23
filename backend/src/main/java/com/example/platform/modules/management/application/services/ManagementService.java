package com.example.platform.modules.management.application.services;

import com.example.platform.modules.accesscontrol.domain.entities.PlatformModule;
import com.example.platform.modules.accesscontrol.domain.repositories.PlatformModuleRepository;
import com.example.platform.modules.ecommerce.domain.entities.Order;
import com.example.platform.modules.ecommerce.domain.enums.OrderStatus;
import com.example.platform.modules.ecommerce.domain.repositories.OrderRepository;
import com.example.platform.modules.identity.domain.entities.User;
import com.example.platform.modules.identity.domain.repositories.UserRepository;
import com.example.platform.modules.management.domain.repositories.AuditLogRepository;
import com.example.platform.modules.scheduling.domain.entities.Schedule;
import com.example.platform.modules.scheduling.domain.enums.ScheduleStatus;
import com.example.platform.modules.scheduling.domain.repositories.ScheduleRepository;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ManagementService {

    private final UserRepository userRepository;
    private final PlatformModuleRepository platformModuleRepository;
    private final OrderRepository orderRepository;
    private final ScheduleRepository scheduleRepository;
    private final AuditLogRepository auditLogRepository;
    private final JobExplorer jobExplorer;

    public ManagementService(UserRepository userRepository,
                             PlatformModuleRepository platformModuleRepository,
                             OrderRepository orderRepository,
                             ScheduleRepository scheduleRepository,
                             AuditLogRepository auditLogRepository,
                             JobExplorer jobExplorer) {
        this.userRepository = userRepository;
        this.platformModuleRepository = platformModuleRepository;
        this.orderRepository = orderRepository;
        this.scheduleRepository = scheduleRepository;
        this.auditLogRepository = auditLogRepository;
        this.jobExplorer = jobExplorer;
    }

    public Map<String, Object> getDashboard() {
        List<User> users = userRepository.findAll();
        List<Order> orders = orderRepository.findAll();
        List<Schedule> schedules = scheduleRepository.findAll();
        List<PlatformModule> modules = platformModuleRepository.findAll();

        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalUsers", users.size());
        dashboard.put("activeUsers", users.stream().filter(User::isEnabled).count());
        dashboard.put("totalModules", modules.size());
        dashboard.put("totalOrders", orders.size());
        dashboard.put("totalSchedules", schedules.size());
        dashboard.put("pendingOrders", orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.CREATED || o.getStatus() == OrderStatus.WAITING_PAYMENT)
                .count());

        LocalDate today = LocalDate.now();
        dashboard.put("todaySchedules", schedules.stream()
                .filter(s -> s.getStartTime().toLocalDate().equals(today))
                .count());

        return dashboard;
    }

    public Map<String, Object> getUserMetrics() {
        List<User> users = userRepository.findAll();
        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        Map<String, Object> metrics = new HashMap<>();
        metrics.put("total", users.size());
        metrics.put("active", users.stream().filter(User::isEnabled).count());
        metrics.put("disabled", users.stream().filter(u -> !u.isEnabled()).count());
        metrics.put("newThisMonth", users.stream()
                .filter(u -> u.getCreatedAt() != null && u.getCreatedAt().isAfter(startOfMonth))
                .count());

        return metrics;
    }

    public Map<String, Object> getOrderMetrics() {
        List<Order> orders = orderRepository.findAll();

        BigDecimal totalRevenue = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.PAID || o.getStatus() == OrderStatus.DELIVERED || o.getStatus() == OrderStatus.SHIPPED)
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long paidOrderCount = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.PAID || o.getStatus() == OrderStatus.DELIVERED || o.getStatus() == OrderStatus.SHIPPED)
                .count();

        Map<String, Object> metrics = new HashMap<>();
        metrics.put("total", orders.size());
        metrics.put("byStatus", orders.stream()
                .collect(Collectors.groupingBy(o -> o.getStatus().name(), Collectors.counting())));
        metrics.put("totalRevenue", totalRevenue);
        metrics.put("averageOrderValue", paidOrderCount > 0
                ? totalRevenue.divide(BigDecimal.valueOf(paidOrderCount), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO);

        return metrics;
    }

    public Map<String, Object> getScheduleMetrics() {
        List<Schedule> schedules = scheduleRepository.findAll();
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.atTime(LocalTime.MAX);
        LocalDateTime weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();
        LocalDateTime weekEnd = today.atTime(LocalTime.MAX);

        Map<String, Object> metrics = new HashMap<>();
        metrics.put("total", schedules.size());
        metrics.put("byStatus", schedules.stream()
                .collect(Collectors.groupingBy(s -> s.getStatus().name(), Collectors.counting())));
        metrics.put("todayCount", schedules.stream()
                .filter(s -> !s.getStartTime().isBefore(todayStart) && !s.getStartTime().isAfter(todayEnd))
                .count());
        metrics.put("thisWeekCount", schedules.stream()
                .filter(s -> !s.getStartTime().isBefore(weekStart) && !s.getStartTime().isAfter(weekEnd))
                .count());

        return metrics;
    }

    public Map<String, Object> getEtlMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        try {
            List<String> jobNames = jobExplorer.getJobNames();
            int totalJobs = jobNames.size();

            long completed = 0;
            long failed = 0;
            long running = 0;

            for (String jobName : jobNames) {
                var jobInstances = jobExplorer.getJobInstances(jobName, 0, 100);
                for (var jobInstance : jobInstances) {
                    for (JobExecution execution : jobExplorer.getJobExecutions(jobInstance)) {
                        switch (execution.getStatus()) {
                            case COMPLETED -> completed++;
                            case FAILED -> failed++;
                            case STARTED, STARTING -> running++;
                        }
                    }
                }
            }

            metrics.put("totalJobs", totalJobs);
            metrics.put("completed", completed);
            metrics.put("failed", failed);
            metrics.put("running", running);
        } catch (Exception e) {
            metrics.put("totalJobs", 0);
            metrics.put("completed", 0);
            metrics.put("failed", 0);
            metrics.put("running", 0);
            metrics.put("error", e.getMessage());
        }

        return metrics;
    }

    public Page<com.example.platform.modules.management.domain.entities.AuditLog> getAuditLogs(int page, int size) {
        return auditLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size));
    }
}
