package com.example.platform.modules.ecommerce.infrastructure.messaging;

import com.example.platform.modules.ecommerce.domain.entities.OrderOutbox;
import com.example.platform.modules.ecommerce.domain.entities.OrderOutbox.OutboxStatus;
import com.example.platform.modules.ecommerce.domain.repositories.OrderOutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@ConditionalOnProperty(name = "spring.kafka.bootstrap-servers")
@RequiredArgsConstructor
public class OrderOutboxPublisher {

    private final OrderOutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${outbox.poller.batch-size:50}")
    private int batchSize;

    @Scheduled(fixedDelayString = "${outbox.poller.fixed-delay-ms:5000}")
    public void publishPendingEvents() {
        List<OrderOutbox> pendingEvents = outboxRepository.findByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);
        if (pendingEvents.isEmpty()) {
            return;
        }

        List<OrderOutbox> batch = pendingEvents.size() > batchSize
                ? pendingEvents.subList(0, batchSize)
                : pendingEvents;

        for (OrderOutbox event : batch) {
            try {
                kafkaTemplate.send(event.getEventType(), event.getAggregateId(), event.getPayload()).get();
                markAsSent(event);
                log.debug("Published outbox event {} for aggregate {}", event.getEventType(), event.getAggregateId());
            } catch (Exception e) {
                log.error("Failed to publish outbox event {} for aggregate {}: {}",
                        event.getEventType(), event.getAggregateId(), e.getMessage());
                markAsFailed(event);
            }
        }
    }

    @Transactional
    public void markAsSent(OrderOutbox event) {
        event.setStatus(OutboxStatus.SENT);
        event.setProcessedAt(LocalDateTime.now());
        outboxRepository.save(event);
    }

    @Transactional
    public void markAsFailed(OrderOutbox event) {
        event.setStatus(OutboxStatus.FAILED);
        outboxRepository.save(event);
    }
}
