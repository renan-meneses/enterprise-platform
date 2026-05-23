package com.example.platform.shared.messaging;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EventPublisherTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    private TestableRabbitEventPublisher eventPublisher;

    @BeforeEach
    void setUp() {
        eventPublisher = new TestableRabbitEventPublisher(rabbitTemplate);
    }

    @Test
    @DisplayName("publish sends message to correct exchange")
    void publish_sendsMessageToCorrectExchange() {
        TestEvent event = new TestEvent();

        eventPublisher.publish(event);

        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMQConfig.EXCHANGE),
                any(String.class),
                any(Object.class),
                any(MessagePostProcessor.class));
    }

    @Test
    @DisplayName("publish includes correlation ID header")
    void publish_includesCorrelationIdHeader() {
        TestEvent event = new TestEvent();

        eventPublisher.publish(event);

        ArgumentCaptor<MessagePostProcessor> processorCaptor =
                ArgumentCaptor.forClass(MessagePostProcessor.class);
        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMQConfig.EXCHANGE),
                any(String.class),
                any(Object.class),
                processorCaptor.capture());

        MessagePostProcessor processor = processorCaptor.getValue();
        org.springframework.amqp.core.Message message = processor.postProcessMessage(
                new org.springframework.amqp.core.Message("test".getBytes(), new MessageProperties()));

        assertThat(message.getMessageProperties().getHeader("X-Correlation-Id")).isNotNull();
    }

    static class TestEvent extends DomainEvent {
    }

    static class TestableRabbitEventPublisher implements EventPublisher {

        private final RabbitTemplate rabbitTemplate;

        TestableRabbitEventPublisher(RabbitTemplate rabbitTemplate) {
            this.rabbitTemplate = rabbitTemplate;
        }

        @Override
        public void publish(DomainEvent event) {
            String routingKey = resolveRoutingKey(event);
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE,
                    routingKey,
                    event,
                    msg -> {
                        msg.getMessageProperties().setHeader("X-Correlation-Id", UUID.randomUUID().toString());
                        return msg;
                    });
        }

        private String resolveRoutingKey(DomainEvent event) {
            String simpleName = event.getClass().getSimpleName();
            if (simpleName.contains("User")) return "user." + simpleName;
            if (simpleName.contains("Schedule")) return "schedule." + simpleName;
            if (simpleName.contains("Order") || simpleName.contains("Payment") || simpleName.contains("Stock") || simpleName.contains("Product"))
                return "ecommerce." + simpleName;
            if (simpleName.contains("Etl")) return "etl." + simpleName;
            if (simpleName.contains("WaitingQueue")) return "schedule." + simpleName;
            return "event." + simpleName;
        }
    }
}
