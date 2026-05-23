package com.example.platform.modules.ecommerce.application;

import com.example.platform.modules.ecommerce.application.services.ProductService;
import com.example.platform.modules.ecommerce.domain.entities.Product;
import com.example.platform.modules.ecommerce.domain.enums.StockMovementType;
import com.example.platform.modules.ecommerce.domain.exceptions.InsufficientStockException;
import com.example.platform.modules.ecommerce.domain.repositories.ProductRepository;
import com.example.platform.modules.ecommerce.domain.repositories.StockMovementRepository;
import com.example.platform.modules.ecommerce.interfaces.dtos.CreateProductRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private StockMovementRepository stockMovementRepository;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    private ProductService productService;

    private UUID productId;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository, stockMovementRepository, eventPublisher);
        productId = UUID.randomUUID();
    }

    @Test
    @DisplayName("createProduct creates product")
    void createProduct_createsProduct() {
        CreateProductRequest request = new CreateProductRequest(
                "Test Product", "Description", new BigDecimal("29.99"),
                UUID.randomUUID(), "image.jpg", "SKU001", 10, 5);
        Product savedProduct = Product.builder()
                .id(productId)
                .name("Test Product")
                .price(new BigDecimal("29.99"))
                .sku("SKU001")
                .stockQuantity(10)
                .build();
        when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

        Product result = productService.create(request);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Test Product");
        assertThat(result.getSku()).isEqualTo("SKU001");
    }

    @Test
    @DisplayName("adjustStock increases stock")
    void adjustStock_increasesStock() {
        Product product = Product.builder()
                .id(productId)
                .name("Test Product")
                .stockQuantity(10)
                .build();
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        productService.adjustStock(productId, 5, StockMovementType.INBOUND, "SUPPLIER", "ref123");

        assertThat(product.getStockQuantity()).isEqualTo(15);
        verify(stockMovementRepository).save(any());
    }

    @Test
    @DisplayName("adjustStock throws InsufficientStockException when removing more than available")
    void adjustStock_insufficientStock_throwsInsufficientStockException() {
        Product product = Product.builder()
                .id(productId)
                .name("Test Product")
                .stockQuantity(3)
                .build();
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.adjustStock(productId, 10, StockMovementType.OUTBOUND, "ORDER", "order123"))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock");
    }
}
