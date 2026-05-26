package com.example.platform.modules.ecommerce.interfaces.controllers;

import com.example.platform.modules.ecommerce.application.services.OrderService;
import com.example.platform.modules.ecommerce.domain.entities.Order;
import com.example.platform.modules.ecommerce.domain.entities.Payment;
import com.example.platform.modules.ecommerce.interfaces.dtos.CreateOrderRequest;
import com.example.platform.modules.ecommerce.interfaces.dtos.OrderResponse;
import com.example.platform.modules.ecommerce.interfaces.dtos.PaymentResponse;
import com.example.platform.modules.ecommerce.interfaces.mappers.OrderMapper;
import com.example.platform.shared.security.CurrentUserId;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @CurrentUserId UUID userId,
            @Valid @RequestBody CreateOrderRequest request) {
        Order order = orderService.createOrder(userId, request.shippingAddress(), request.notes());
        return ResponseEntity.status(HttpStatus.CREATED).body(orderMapper.toResponse(order));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> listUserOrders(@CurrentUserId UUID userId) {
        List<OrderResponse> orders = orderService.listUserOrders(userId).stream()
            .map(orderMapper::toResponse)
            .toList();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable UUID id, @CurrentUserId UUID userId) {
        Order order = orderService.getOrderByIdAndUser(id, userId);
        return ResponseEntity.ok(orderMapper.toResponse(order));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable UUID id,
            @CurrentUserId UUID userId,
            @RequestParam String reason) {
        Order order = orderService.cancelOrder(id, userId, reason);
        return ResponseEntity.ok(orderMapper.toResponse(order));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasAuthority('SCOPE_admin')")
    public ResponseEntity<List<OrderResponse>> listAllOrders() {
        List<OrderResponse> orders = orderService.listAllOrders().stream()
            .map(orderMapper::toResponse)
            .toList();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}/payment")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable UUID id) {
        Payment payment = orderService.getPaymentByOrderId(id);
        return ResponseEntity.ok(new PaymentResponse(
            payment.getId(),
            payment.getOrderId(),
            payment.getAmount(),
            payment.getStatus(),
            payment.getPaymentMethod(),
            payment.getTransactionId(),
            payment.getCreatedAt(),
            payment.getUpdatedAt()
        ));
    }
}
