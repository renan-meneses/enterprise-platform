package com.example.platform.modules.ecommerce.domain.repositories;

import com.example.platform.modules.ecommerce.domain.entities.OrderOutbox;
import com.example.platform.modules.ecommerce.domain.entities.OrderOutbox.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderOutboxRepository extends JpaRepository<OrderOutbox, UUID> {
    List<OrderOutbox> findByStatusOrderByCreatedAtAsc(OutboxStatus status);
}
