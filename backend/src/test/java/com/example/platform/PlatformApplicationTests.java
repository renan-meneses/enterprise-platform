package com.example.platform;

import com.example.platform.modules.ecommerce.infrastructure.messaging.OrderOutboxPublisher;
import com.example.platform.shared.messaging.EventPublisher;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
class PlatformApplicationTests {

    @MockBean
    private EventPublisher eventPublisher;

    @MockBean
    private OrderOutboxPublisher orderOutboxPublisher;

    @MockBean
    private JwtDecoder jwtDecoder;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.autoconfigure.exclude", () ->
                "org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration");
        registry.add("spring.data.mongodb.host", () -> "localhost");
        registry.add("spring.data.mongodb.port", () -> "27017");
        registry.add("spring.data.mongodb.database", () -> "test");
        registry.add("spring.rabbitmq.host", () -> "localhost");
        registry.add("spring.rabbitmq.port", () -> "5672");
        registry.add("spring.security.oauth2.client.registration.google.client-id", () -> "test-client-id");
        registry.add("spring.security.oauth2.client.registration.google.client-secret", () -> "test-client-secret");
        registry.add("jwt.secret", () -> "dGhpcyBpcyBhIHNlY3JldCBrZXkgdGhhdCBpcyBhdCBsZWFzdCAyNTYgYml0cyBsb25n");
        registry.add("jwt.access-expiration-seconds", () -> "3600");
        registry.add("jwt.refresh-expiration-seconds", () -> "86400");
    }

    @Test
    void contextLoads() {
    }
}
