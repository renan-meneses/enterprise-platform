package com.example.platform.shared.config;

import com.example.platform.modules.accesscontrol.domain.entities.PlatformModule;
import com.example.platform.modules.accesscontrol.domain.repositories.AccessRuleRepository;
import com.example.platform.modules.accesscontrol.domain.repositories.PermissionRepository;
import com.example.platform.modules.accesscontrol.domain.repositories.PlatformModuleRepository;
import com.example.platform.modules.accesscontrol.domain.repositories.RoleRepository;
import com.example.platform.modules.ecommerce.infrastructure.messaging.OrderOutboxPublisher;
import com.example.platform.modules.identity.domain.entities.User;
import com.example.platform.modules.identity.domain.repositories.UserRepository;
import com.example.platform.shared.messaging.EventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
class DataInitializerTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @MockBean
    private EventPublisher eventPublisher;

    @MockBean
    private OrderOutboxPublisher orderOutboxPublisher;

    @MockBean
    private JwtDecoder jwtDecoder;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
        registry.add("spring.data.mongodb.host", () -> "localhost");
        registry.add("spring.data.mongodb.port", () -> "27017");
        registry.add("spring.data.mongodb.database", () -> "test");
        registry.add("spring.rabbitmq.host", () -> "localhost");
        registry.add("spring.rabbitmq.port", () -> "5672");
        registry.add("spring.autoconfigure.exclude", () ->
                "org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration");
        registry.add("spring.security.oauth2.client.registration.google.client-id", () -> "test-client-id");
        registry.add("spring.security.oauth2.client.registration.google.client-secret", () -> "test-client-secret");
        registry.add("initial.admin.name", () -> "Admin");
        registry.add("initial.admin.email", () -> "admin@platform.com");
        registry.add("initial.admin.password", () -> "admin123");
        registry.add("jwt.secret", () -> "dGhpcyBpcyBhIHNlY3JldCBrZXkgdGhhdCBpcyBhdCBsZWFzdCAyNTYgYml0cyBsb25n");
        registry.add("jwt.access-expiration-seconds", () -> "3600");
        registry.add("jwt.refresh-expiration-seconds", () -> "86400");
        registry.add("payment.approval-rate", () -> "0.8");
    }

    @Autowired
    private PlatformModuleRepository moduleRepository;
    @Autowired
    private PermissionRepository permissionRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private AccessRuleRepository accessRuleRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void cleanUp() {
        userRepository.deleteAll();
        accessRuleRepository.deleteAll();
        permissionRepository.deleteAll();
        roleRepository.deleteAll();
        moduleRepository.deleteAll();
    }

    @Test
    @DisplayName("Creates default modules when DB empty")
    void createsDefaultModulesWhenDbEmpty() {
        DataInitializer initializer = new DataInitializer(
                moduleRepository, permissionRepository, roleRepository,
                accessRuleRepository, userRepository, passwordEncoder,
                new AdminProperties("Admin", "admin@platform.com", "admin123"));
        initializer.run();

        assertThat(moduleRepository.count()).isEqualTo(6);
        assertThat(moduleRepository.findByCode("IDENTITY")).isPresent();
        assertThat(moduleRepository.findByCode("ACCESS_CONTROL")).isPresent();
        assertThat(moduleRepository.findByCode("SCHEDULING")).isPresent();
        assertThat(moduleRepository.findByCode("ECOMMERCE")).isPresent();
        assertThat(moduleRepository.findByCode("MANAGEMENT")).isPresent();
        assertThat(moduleRepository.findByCode("ETL")).isPresent();
    }

    @Test
    @DisplayName("Does not create modules when they already exist")
    void doesNotCreateModulesWhenAlreadyExist() {
        PlatformModule existing = new PlatformModule();
        existing.setId(UUID.randomUUID());
        existing.setCode("IDENTITY");
        existing.setName("Identity");
        existing.setEnabled(true);
        moduleRepository.save(existing);
        long countBefore = moduleRepository.count();

        DataInitializer initializer = new DataInitializer(
                moduleRepository, permissionRepository, roleRepository,
                accessRuleRepository, userRepository, passwordEncoder,
                new AdminProperties("Admin", "admin@platform.com", "admin123"));
        initializer.run();

        assertThat(moduleRepository.count()).isEqualTo(countBefore);
    }

    @Test
    @DisplayName("Creates admin user with ADMIN role")
    void createsAdminUserWithAdminRole() {
        DataInitializer initializer = new DataInitializer(
                moduleRepository, permissionRepository, roleRepository,
                accessRuleRepository, userRepository, passwordEncoder,
                new AdminProperties("Admin", "admin@platform.com", "admin123"));
        initializer.run();

        Optional<User> adminOpt = userRepository.findByEmail("admin@platform.com");
        assertThat(adminOpt).isPresent();
        User admin = adminOpt.get();
        assertThat(admin.getName()).isEqualTo("Admin");
        assertThat(admin.getRoles()).contains("ADMIN");
        assertThat(admin.isEnabled()).isTrue();
    }

    @Test
    @DisplayName("Admin has all modules assigned")
    void adminHasAllModulesAssigned() {
        DataInitializer initializer = new DataInitializer(
                moduleRepository, permissionRepository, roleRepository,
                accessRuleRepository, userRepository, passwordEncoder,
                new AdminProperties("Admin", "admin@platform.com", "admin123"));
        initializer.run();

        Optional<User> adminOpt = userRepository.findByEmail("admin@platform.com");
        assertThat(adminOpt).isPresent();
        User admin = adminOpt.get();
        assertThat(admin.getModules()).contains(
                "IDENTITY", "ACCESS_CONTROL", "SCHEDULING", "ECOMMERCE", "MANAGEMENT", "ETL");
    }
}
