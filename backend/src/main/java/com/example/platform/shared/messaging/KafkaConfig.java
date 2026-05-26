package com.example.platform.shared.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "spring.kafka.bootstrap-servers")
public class KafkaConfig {

    public static final String ORDER_CREATED_TOPIC = "ecommerce.order.created";
    public static final String ORDER_CANCELLED_TOPIC = "ecommerce.order.cancelled";
    public static final String PAYMENT_APPROVED_TOPIC = "ecommerce.payment.approved";
    public static final String PAYMENT_REJECTED_TOPIC = "ecommerce.payment.rejected";

    @Bean
    public NewTopic orderCreatedTopic() {
        return TopicBuilder.name(ORDER_CREATED_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderCancelledTopic() {
        return TopicBuilder.name(ORDER_CANCELLED_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic paymentApprovedTopic() {
        return TopicBuilder.name(PAYMENT_APPROVED_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic paymentRejectedTopic() {
        return TopicBuilder.name(PAYMENT_REJECTED_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
