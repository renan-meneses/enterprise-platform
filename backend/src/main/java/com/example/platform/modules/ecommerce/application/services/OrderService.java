package com.example.platform.modules.ecommerce.application.services;

import com.example.platform.modules.ecommerce.domain.entities.Cart;
import com.example.platform.modules.ecommerce.domain.entities.CartItem;
import com.example.platform.modules.ecommerce.domain.entities.Order;
import com.example.platform.modules.ecommerce.domain.entities.OrderItem;
import com.example.platform.modules.ecommerce.domain.entities.OrderOutbox;
import com.example.platform.modules.ecommerce.domain.entities.Payment;
import com.example.platform.modules.ecommerce.domain.entities.Product;
import com.example.platform.modules.ecommerce.domain.entities.StockMovement;
import com.example.platform.modules.ecommerce.domain.enums.OrderStatus;
import com.example.platform.modules.ecommerce.domain.enums.PaymentStatus;
import com.example.platform.modules.ecommerce.domain.enums.StockMovementType;
import com.example.platform.modules.ecommerce.domain.exceptions.InsufficientStockException;
import com.example.platform.modules.ecommerce.domain.exceptions.InvalidOrderStatusException;
import com.example.platform.modules.ecommerce.domain.repositories.CartRepository;
import com.example.platform.modules.ecommerce.domain.repositories.OrderOutboxRepository;
import com.example.platform.modules.ecommerce.domain.repositories.OrderRepository;
import com.example.platform.modules.ecommerce.domain.repositories.PaymentRepository;
import com.example.platform.modules.ecommerce.domain.repositories.ProductRepository;
import com.example.platform.modules.ecommerce.domain.repositories.StockMovementRepository;
import com.example.platform.shared.config.PaymentProperties;
import com.example.platform.shared.exceptions.EntityNotFoundException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;
    private final OrderOutboxRepository outboxRepository;
    private final PaymentProperties paymentProperties;
    private final ObjectMapper objectMapper;

    public Order createOrder(UUID userId, String shippingAddress, String notes) {
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new EntityNotFoundException("Cart not found for user: " + userId));

        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getItems()) {
            Product product = productRepository.findByIdWithLock(cartItem.getProductId())
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + cartItem.getProductName()));

            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new InsufficientStockException(
                    "Insufficient stock for product: " + product.getName()
                        + ". Available: " + product.getStockQuantity()
                        + ", Requested: " + cartItem.getQuantity());
            }

            OrderItem orderItem = OrderItem.builder()
                .productId(cartItem.getProductId())
                .productName(cartItem.getProductName())
                .unitPrice(cartItem.getUnitPrice())
                .quantity(cartItem.getQuantity())
                .subtotal(cartItem.getUnitPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())))
                .build();
            total = total.add(orderItem.getSubtotal());
            orderItems.add(orderItem);
        }

        Order order = Order.builder()
            .userId(userId)
            .status(OrderStatus.WAITING_PAYMENT)
            .totalAmount(total)
            .shippingAddress(shippingAddress)
            .notes(notes)
            .items(orderItems)
            .build();

        for (OrderItem item : order.getItems()) {
            item.setOrder(order);
        }
        order = orderRepository.save(order);

        cart.getItems().clear();
        cartRepository.save(cart);

        saveOutboxEvent(order.getId().toString(), "ecommerce.order.created",
            Map.of("orderId", order.getId(), "userId", userId, "total", total));

        Payment payment = simulatePayment(order);
        paymentRepository.save(payment);

        if (payment.getStatus() == PaymentStatus.APPROVED) {
            order.setStatus(OrderStatus.PAID);
            order.setPaidAt(LocalDateTime.now());
            order = orderRepository.save(order);

            for (OrderItem item : orderItems) {
                Product product = productRepository.findByIdWithLock(item.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("Product not found: " + item.getProductName()));
                product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
                productRepository.save(product);

                StockMovement movement = StockMovement.builder()
                    .productId(product.getId())
                    .quantity(item.getQuantity())
                    .type(StockMovementType.OUTBOUND)
                    .referenceType("ORDER")
                    .referenceId(order.getId().toString())
                    .build();
                stockMovementRepository.save(movement);
            }

            saveOutboxEvent(order.getId().toString(), "ecommerce.payment.approved",
                Map.of("paymentId", payment.getId(), "orderId", order.getId(), "userId", userId));
        } else {
            order.setStatus(OrderStatus.PAYMENT_FAILED);
            order = orderRepository.save(order);
            saveOutboxEvent(order.getId().toString(), "ecommerce.payment.rejected",
                Map.of("paymentId", payment.getId(), "orderId", order.getId(), "reason", payment.getFailureReason()));
        }

        return order;
    }

    public Order cancelOrder(UUID orderId, UUID userId, String reason) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));

        if (!List.of(OrderStatus.CREATED, OrderStatus.WAITING_PAYMENT, OrderStatus.PAID).contains(order.getStatus())) {
            throw new InvalidOrderStatusException("Cannot cancel order in status: " + order.getStatus());
        }

        if (order.getStatus() == OrderStatus.PAID) {
            for (OrderItem item : order.getItems()) {
                Product product = productRepository.findByIdWithLock(item.getProductId())
                    .orElseThrow(() -> new EntityNotFoundException("Product not found: " + item.getProductName()));
                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                productRepository.save(product);

                StockMovement movement = StockMovement.builder()
                    .productId(product.getId())
                    .quantity(item.getQuantity())
                    .type(StockMovementType.RETURN)
                    .referenceType("ORDER_CANCELLATION")
                    .referenceId(order.getId().toString())
                    .build();
                stockMovementRepository.save(movement);
            }
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now());
        order.setCancellationReason(reason);
        order = orderRepository.save(order);

        saveOutboxEvent(order.getId().toString(), "ecommerce.order.cancelled",
            Map.of("orderId", order.getId(), "userId", userId, "reason", reason));

        return order;
    }

    @Transactional(readOnly = true)
    public Order getOrderByIdAndUser(UUID orderId, UUID userId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
            .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));
    }

    @Transactional(readOnly = true)
    public List<Order> listUserOrders(UUID userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public Order getOrderById(UUID id) {
        return orderRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Order not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Order> listAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    private void saveOutboxEvent(String aggregateId, String eventType, Object data) {
        try {
            String payload = objectMapper.writeValueAsString(data);
            OrderOutbox outbox = OrderOutbox.builder()
                .aggregateId(aggregateId)
                .eventType(eventType)
                .payload(payload)
                .build();
            outboxRepository.save(outbox);
            log.debug("Saved outbox event {} for aggregate {}", eventType, aggregateId);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize outbox payload for event {}: {}", eventType, e.getMessage());
            throw new RuntimeException("Failed to create outbox event", e);
        }
    }

    private Payment simulatePayment(Order order) {
        Payment payment = Payment.builder()
            .id(UUID.randomUUID())
            .orderId(order.getId())
            .amount(order.getTotalAmount())
            .paymentMethod("CREDIT_CARD")
            .approvalRate(paymentProperties.approvalRate())
            .build();

        payment.setTransactionId(UUID.randomUUID().toString());

        boolean approved = Math.random() < paymentProperties.approvalRate();

        if (approved) {
            payment.setStatus(PaymentStatus.APPROVED);
        } else {
            payment.setStatus(PaymentStatus.REJECTED);
            payment.setFailureReason("Payment rejected by payment gateway");
        }

        return payment;
    }

    @Transactional(readOnly = true)
    public Payment getPaymentByOrderId(UUID orderId) {
        return paymentRepository.findByOrderId(orderId)
            .orElseThrow(() -> new EntityNotFoundException("Payment not found for order: " + orderId));
    }
}
