package com.example.platform.modules.ecommerce.application.services;

import com.example.platform.modules.ecommerce.application.events.OrderCancelledEvent;
import com.example.platform.modules.ecommerce.application.events.OrderCreatedEvent;
import com.example.platform.modules.ecommerce.application.events.PaymentApprovedEvent;
import com.example.platform.modules.ecommerce.application.events.PaymentRejectedEvent;
import com.example.platform.modules.ecommerce.domain.entities.Cart;
import com.example.platform.modules.ecommerce.domain.entities.CartItem;
import com.example.platform.modules.ecommerce.domain.entities.Order;
import com.example.platform.modules.ecommerce.domain.entities.OrderItem;
import com.example.platform.modules.ecommerce.domain.entities.Payment;
import com.example.platform.modules.ecommerce.domain.entities.Product;
import com.example.platform.modules.ecommerce.domain.entities.StockMovement;
import com.example.platform.modules.ecommerce.domain.enums.OrderStatus;
import com.example.platform.modules.ecommerce.domain.enums.PaymentStatus;
import com.example.platform.modules.ecommerce.domain.enums.StockMovementType;
import com.example.platform.modules.ecommerce.domain.exceptions.InvalidOrderStatusException;
import com.example.platform.modules.ecommerce.domain.repositories.CartRepository;
import com.example.platform.modules.ecommerce.domain.repositories.OrderRepository;
import com.example.platform.modules.ecommerce.domain.repositories.PaymentRepository;
import com.example.platform.modules.ecommerce.domain.repositories.ProductRepository;
import com.example.platform.modules.ecommerce.domain.repositories.StockMovementRepository;
import com.example.platform.shared.config.PaymentProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final PaymentProperties paymentProperties;

    public Order createOrder(UUID userId, String shippingAddress, String notes) {
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new RuntimeException("Cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Order order = Order.builder()
            .userId(userId)
            .status(OrderStatus.WAITING_PAYMENT)
            .shippingAddress(shippingAddress)
            .notes(notes)
            .build();

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cart.getItems()) {
            Product product = productRepository.findById(cartItem.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found: " + cartItem.getProductName()));

            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }

            OrderItem orderItem = OrderItem.builder()
                .productId(cartItem.getProductId())
                .productName(cartItem.getProductName())
                .unitPrice(cartItem.getUnitPrice())
                .quantity(cartItem.getQuantity())
                .subtotal(cartItem.getUnitPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())))
                .order(order)
                .build();
            total = total.add(orderItem.getSubtotal());
            orderItems.add(orderItem);
        }

        order.setTotalAmount(total);
        order.setItems(orderItems);
        order = orderRepository.save(order);

        cart.getItems().clear();
        cartRepository.save(cart);

        eventPublisher.publishEvent(new OrderCreatedEvent(order.getId(), userId, total));

        Payment payment = simulatePayment(order);
        paymentRepository.save(payment);

        if (payment.getStatus() == PaymentStatus.APPROVED) {
            order.setStatus(OrderStatus.PAID);
            order.setPaidAt(LocalDateTime.now());
            order = orderRepository.save(order);

            for (OrderItem item : order.getItems()) {
                Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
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

            eventPublisher.publishEvent(new PaymentApprovedEvent(payment.getId(), order.getId(), userId));
        } else {
            order.setStatus(OrderStatus.PAYMENT_FAILED);
            order = orderRepository.save(order);
            eventPublisher.publishEvent(new PaymentRejectedEvent(payment.getId(), order.getId(), payment.getFailureReason()));
        }

        return order;
    }

    public Order cancelOrder(UUID orderId, UUID userId, String reason) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!List.of(OrderStatus.CREATED, OrderStatus.WAITING_PAYMENT, OrderStatus.PAID).contains(order.getStatus())) {
            throw new InvalidOrderStatusException("Cannot cancel order in status: " + order.getStatus());
        }

        if (order.getStatus() == OrderStatus.PAID) {
            for (OrderItem item : order.getItems()) {
                Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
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

        eventPublisher.publishEvent(new OrderCancelledEvent(order.getId(), userId, reason));

        return order;
    }

    @Transactional(readOnly = true)
    public List<Order> listUserOrders(UUID userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public Order getOrderById(UUID id) {
        return orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @Transactional(readOnly = true)
    public List<Order> listAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    private Payment simulatePayment(Order order) {
        Payment payment = Payment.builder()
            .orderId(order.getId())
            .amount(order.getTotalAmount())
            .paymentMethod("CREDIT_CARD")
            .approvalRate(paymentProperties.getApprovalRate())
            .build();

        payment.setTransactionId(UUID.randomUUID().toString());

        boolean approved = Math.random() < paymentProperties.getApprovalRate();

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
            .orElseThrow(() -> new RuntimeException("Payment not found for order: " + orderId));
    }
}
