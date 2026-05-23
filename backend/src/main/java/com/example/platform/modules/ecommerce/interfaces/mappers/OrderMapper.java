package com.example.platform.modules.ecommerce.interfaces.mappers;

import com.example.platform.modules.ecommerce.domain.entities.Order;
import com.example.platform.modules.ecommerce.domain.entities.OrderItem;
import com.example.platform.modules.ecommerce.interfaces.dtos.OrderItemResponse;
import com.example.platform.modules.ecommerce.interfaces.dtos.OrderResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderMapper {

    public OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
            .map(this::toItemResponse)
            .toList();

        return new OrderResponse(
            order.getId(),
            order.getUserId(),
            order.getStatus(),
            order.getTotalAmount(),
            order.getShippingAddress(),
            order.getNotes(),
            items,
            order.getCreatedAt(),
            order.getUpdatedAt(),
            order.getPaidAt(),
            order.getCancelledAt(),
            order.getCancellationReason()
        );
    }

    public OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(
            item.getId(),
            item.getProductId(),
            item.getProductName(),
            item.getUnitPrice(),
            item.getQuantity(),
            item.getSubtotal()
        );
    }
}
