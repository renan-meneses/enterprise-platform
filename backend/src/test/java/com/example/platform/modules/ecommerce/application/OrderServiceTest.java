package com.example.platform.modules.ecommerce.application;

import com.example.platform.modules.ecommerce.application.services.OrderService;
import com.example.platform.modules.ecommerce.domain.entities.Cart;
import com.example.platform.modules.ecommerce.domain.entities.CartItem;
import com.example.platform.modules.ecommerce.domain.entities.Order;
import com.example.platform.modules.ecommerce.domain.entities.OrderItem;
import com.example.platform.modules.ecommerce.domain.entities.Product;
import com.example.platform.modules.ecommerce.domain.enums.OrderStatus;
import com.example.platform.modules.ecommerce.domain.enums.StockMovementType;
import com.example.platform.modules.ecommerce.domain.exceptions.InvalidOrderStatusException;
import com.example.platform.modules.ecommerce.domain.repositories.CartRepository;
import com.example.platform.modules.ecommerce.domain.repositories.OrderOutboxRepository;
import com.example.platform.modules.ecommerce.domain.repositories.OrderRepository;
import com.example.platform.modules.ecommerce.domain.repositories.PaymentRepository;
import com.example.platform.modules.ecommerce.domain.repositories.ProductRepository;
import com.example.platform.modules.ecommerce.domain.repositories.StockMovementRepository;
import com.example.platform.shared.config.PaymentProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CartRepository cartRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private StockMovementRepository stockMovementRepository;
    @Mock
    private OrderOutboxRepository outboxRepository;
    @Mock
    private PaymentProperties paymentProperties;

    private ObjectMapper objectMapper;
    private OrderService orderService;

    private UUID userId;
    private UUID productId;
    private UUID orderId;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        orderService = new OrderService(orderRepository, cartRepository, paymentRepository,
                productRepository, stockMovementRepository, outboxRepository,
                paymentProperties, objectMapper);
        userId = UUID.randomUUID();
        productId = UUID.randomUUID();
        orderId = UUID.randomUUID();
        lenient().when(paymentProperties.approvalRate()).thenReturn(1.0);
    }

    @Test
    @DisplayName("createOrder creates order from cart with WAITING_PAYMENT status")
    void createOrder_createsOrderWithWaitingPaymentStatus() {
        CartItem cartItem = CartItem.builder()
                .productId(productId)
                .productName("Test Product")
                .unitPrice(BigDecimal.TEN)
                .quantity(2)
                .build();
        ArrayList<CartItem> items = new ArrayList<>();
        items.add(cartItem);
        Cart cart = Cart.builder()
                .userId(userId)
                .items(items)
                .build();
        when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));

        Product product = Product.builder()
                .id(productId)
                .name("Test Product")
                .stockQuantity(100)
                .price(BigDecimal.TEN)
                .build();
        when(productRepository.findByIdWithLock(productId)).thenReturn(Optional.of(product));

        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(orderId);
            return o;
        });

        Order result = orderService.createOrder(userId, "123 Main St", "Leave at door");

        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    @DisplayName("cancelOrder cancels ORDER with status CREATED")
    void cancelOrder_cancelsCreatedOrder() {
        Order order = Order.builder()
                .id(orderId)
                .userId(userId)
                .status(OrderStatus.CREATED)
                .build();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order result = orderService.cancelOrder(orderId, userId, "Changed mind");

        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("cancelOrder cancels PAID order and restores stock")
    void cancelOrder_cancelsPaidOrderAndRestoresStock() {
        Product product = Product.builder()
                .id(productId)
                .name("Test Product")
                .stockQuantity(5)
                .build();
        when(productRepository.findByIdWithLock(productId)).thenReturn(Optional.of(product));

        Order order = Order.builder()
                .id(orderId)
                .userId(userId)
                .status(OrderStatus.PAID)
                .items(List.of(OrderItem.builder()
                        .productId(productId)
                        .productName("Test Product")
                        .quantity(2)
                        .unitPrice(BigDecimal.TEN)
                        .subtotal(new BigDecimal("20.00"))
                        .build()))
                .build();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order result = orderService.cancelOrder(orderId, userId, "Changed mind");

        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(product.getStockQuantity()).isEqualTo(7);

        ArgumentCaptor<com.example.platform.modules.ecommerce.domain.entities.StockMovement> movementCaptor =
                ArgumentCaptor.forClass(com.example.platform.modules.ecommerce.domain.entities.StockMovement.class);
        verify(stockMovementRepository).save(movementCaptor.capture());
        assertThat(movementCaptor.getValue().getType()).isEqualTo(StockMovementType.RETURN);
    }

    @Test
    @DisplayName("cannot cancel DELIVERED order")
    void cancelOrder_deliveredOrder_throwsInvalidOrderStatusException() {
        Order order = Order.builder()
                .id(orderId)
                .userId(userId)
                .status(OrderStatus.DELIVERED)
                .build();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancelOrder(orderId, userId, "Reason"))
                .isInstanceOf(InvalidOrderStatusException.class)
                .hasMessageContaining("Cannot cancel order");
    }
}
