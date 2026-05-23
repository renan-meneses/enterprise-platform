package com.example.platform.modules.management.application;

import com.example.platform.modules.accesscontrol.domain.entities.PlatformModule;
import com.example.platform.modules.accesscontrol.domain.repositories.PlatformModuleRepository;
import com.example.platform.modules.ecommerce.domain.entities.Order;
import com.example.platform.modules.ecommerce.domain.enums.OrderStatus;
import com.example.platform.modules.ecommerce.domain.repositories.OrderRepository;
import com.example.platform.modules.identity.domain.entities.User;
import com.example.platform.modules.identity.domain.repositories.UserRepository;
import com.example.platform.modules.management.application.services.ManagementService;
import com.example.platform.modules.management.domain.repositories.AuditLogRepository;
import com.example.platform.modules.scheduling.domain.entities.Schedule;
import com.example.platform.modules.scheduling.domain.repositories.ScheduleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.explore.JobExplorer;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ManagementServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PlatformModuleRepository platformModuleRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ScheduleRepository scheduleRepository;
    @Mock
    private AuditLogRepository auditLogRepository;
    @Mock
    private JobExplorer jobExplorer;

    private ManagementService managementService;

    @BeforeEach
    void setUp() {
        managementService = new ManagementService(userRepository, platformModuleRepository,
                orderRepository, scheduleRepository, auditLogRepository, jobExplorer);
    }

    @Test
    @DisplayName("getDashboard returns all required keys")
    void getDashboard_returnsAllRequiredKeys() {
        when(userRepository.findAll()).thenReturn(List.of(
                User.builder().id(UUID.randomUUID()).enabled(true).build(),
                User.builder().id(UUID.randomUUID()).enabled(false).build()
        ));
        when(platformModuleRepository.findAll()).thenReturn(List.of(
                PlatformModule.builder().code("IDENTITY").enabled(true).build()
        ));
        when(orderRepository.findAll()).thenReturn(List.of(
                Order.builder().status(OrderStatus.WAITING_PAYMENT).build(),
                Order.builder().status(OrderStatus.DELIVERED).build()
        ));
        when(scheduleRepository.findAll()).thenReturn(List.of(
                Schedule.builder().startTime(LocalDateTime.now().minusHours(1)).build(),
                Schedule.builder().startTime(LocalDateTime.now().plusDays(1)).build()
        ));

        Map<String, Object> dashboard = managementService.getDashboard();

        assertThat(dashboard).containsKeys(
                "totalUsers", "activeUsers", "totalModules", "totalOrders",
                "totalSchedules", "pendingOrders", "todaySchedules");
        assertThat(dashboard.get("totalUsers")).isEqualTo(2);
        assertThat(dashboard.get("activeUsers")).isEqualTo(1L);
        assertThat(dashboard.get("totalModules")).isEqualTo(1);
        assertThat(dashboard.get("totalOrders")).isEqualTo(2);
        assertThat(dashboard.get("totalSchedules")).isEqualTo(2);
    }

    @Test
    @DisplayName("getUserMetrics returns expected structure")
    void getUserMetrics_returnsExpectedStructure() {
        LocalDateTime lastMonth = LocalDateTime.now().minusMonths(2);
        LocalDateTime thisMonth = LocalDateTime.now().minusDays(5);
        when(userRepository.findAll()).thenReturn(List.of(
                User.builder().id(UUID.randomUUID()).enabled(true).createdAt(thisMonth).build(),
                User.builder().id(UUID.randomUUID()).enabled(false).createdAt(lastMonth).build(),
                User.builder().id(UUID.randomUUID()).enabled(true).createdAt(lastMonth).build()
        ));

        Map<String, Object> metrics = managementService.getUserMetrics();

        assertThat(metrics).containsKeys("total", "active", "disabled", "newThisMonth");
        assertThat(metrics.get("total")).isEqualTo(3);
        assertThat(metrics.get("active")).isEqualTo(2L);
        assertThat(metrics.get("disabled")).isEqualTo(1L);
        assertThat(metrics.get("newThisMonth")).isEqualTo(1L);
    }
}
