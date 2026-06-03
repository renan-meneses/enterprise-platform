package com.example.platform.modules.ecommerce.application;

import com.example.platform.modules.ecommerce.application.services.OrderService;
import com.example.platform.modules.ecommerce.domain.entities.Cart;
import com.example.platform.modules.ecommerce.domain.entities.CartItem;
import com.example.platform.modules.ecommerce.domain.entities.OrderOutbox;
import com.example.platform.modules.ecommerce.domain.entities.Product;
import com.example.platform.modules.ecommerce.domain.repositories.CartRepository;
import com.example.platform.modules.ecommerce.domain.repositories.OrderOutboxRepository;
import com.example.platform.modules.ecommerce.domain.repositories.OrderRepository;
import com.example.platform.modules.ecommerce.domain.repositories.ProductRepository;
import com.example.platform.modules.ecommerce.infrastructure.messaging.OrderOutboxPublisher;
import com.example.platform.shared.messaging.EventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
class CheckoutConcurrencyTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @Container
    static KafkaContainer kafka = new KafkaContainer(
            DockerImageName.parse("confluentinc/cp-kafka:7.4.0"));

    @MockBean
    private EventPublisher eventPublisher;

    @MockBean
    private JwtDecoder jwtDecoder;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private OrderService orderService;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderOutboxRepository outboxRepository;
    @Autowired
    private OrderOutboxPublisher outboxPublisher;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.flyway.enabled", () -> "false");
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.data.mongodb.host", () -> "localhost");
        registry.add("spring.data.mongodb.port", () -> "27017");
        registry.add("spring.data.mongodb.database", () -> "test");

        registry.add("spring.security.oauth2.client.registration.google.client-id", () -> "test-client-id");
        registry.add("spring.security.oauth2.client.registration.google.client-secret", () -> "test-client-secret");
        registry.add("jwt.secret", () -> "dGhpcyBpcyBhIHNlY3JldCBrZXkgdGhhdCBpcyBhdCBsZWFzdCAyNTYgYml0cyBsb25n");
        registry.add("jwt.access-expiration-seconds", () -> "3600");
        registry.add("jwt.refresh-expiration-seconds", () -> "86400");
        registry.add("payment.approval-rate", () -> "1.0");
    }

    @BeforeEach
    void cleanUp() {
        orderRepository.deleteAll();
        outboxRepository.deleteAll();
        cartRepository.deleteAll();
        productRepository.deleteAll();
    }

    @Test
    @DisplayName("Concurrent checkout with pessimistic locking prevents overselling")
    void concurrentCheckout_preventsOverselling() throws Exception {
        int initialStock = 5;
        int numThreads = 10;

        Product product = productRepository.save(Product.builder()
                .name("Concurrency Test Product")
                .price(new BigDecimal("29.99"))
                .categoryId(UUID.randomUUID())
                .sku("CONC-TEST-" + UUID.randomUUID())
                .stockQuantity(initialStock)
                .build());

        List<UUID> userIds = new ArrayList<>();
        for (int i = 0; i < numThreads; i++) {
            UUID userId = UUID.randomUUID();
            userIds.add(userId);

            Cart cart = Cart.builder()
                    .userId(userId)
                    .items(new ArrayList<>())
                    .build();
            cart = cartRepository.save(cart);

            CartItem item = CartItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .unitPrice(product.getPrice())
                    .quantity(1)
                    .cart(cart)
                    .build();
            cart.getItems().add(item);
            cartRepository.save(cart);
        }

        CountDownLatch readyLatch = new CountDownLatch(numThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(numThreads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        for (UUID userId : userIds) {
            new Thread(() -> {
                readyLatch.countDown();
                try {
                    startLatch.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                try {
                    orderService.createOrder(userId, "123 Test St", "Thread test");
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        readyLatch.await(10, TimeUnit.SECONDS);
        startLatch.countDown();
        boolean finished = doneLatch.await(30, TimeUnit.SECONDS);

        assertThat(finished)
                .as("All threads should complete within timeout")
                .isTrue();

        Product finalProduct = productRepository.findById(product.getId())
                .orElseThrow(() -> new AssertionError("Product not found"));

        assertThat(finalProduct.getStockQuantity())
                .as("Final stock should be 0 (all items sold)")
                .isZero();

        assertThat(successCount.get())
                .as("Number of successful checkouts should equal initial stock")
                .isEqualTo(initialStock);

        assertThat(failureCount.get())
                .as("Number of failed checkouts should be threads minus stock")
                .isEqualTo(numThreads - initialStock);

        outboxPublisher.publishPendingEvents();

        List<OrderOutbox> sentEvents = outboxRepository.findAll().stream()
                .filter(e -> e.getStatus() == OrderOutbox.OutboxStatus.SENT)
                .toList();

        long orderCreatedEvents = sentEvents.stream()
                .filter(e -> "ecommerce.order.created".equals(e.getEventType()))
                .count();

        assertThat(orderCreatedEvents)
                .as("Exactly %d 'order.created' outbox events should be SENT".formatted(initialStock))
                .isEqualTo(initialStock);
    }

    @Test
    @DisplayName("Unauthenticated request to orders endpoint returns 401")
    void unauthenticatedRequest_returns401() throws Exception {
        mockMvc.perform(get("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Request without required scope returns 403")
    @WithMockUser(authorities = "SCOPE_read:products")
    void requestWithoutRequiredScope_returns403() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"shippingAddress\":\"123 Main St\",\"notes\":\"\"}"))
                .andExpect(status().isForbidden());
    }
}
