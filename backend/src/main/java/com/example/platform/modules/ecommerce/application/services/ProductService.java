package com.example.platform.modules.ecommerce.application.services;

import com.example.platform.modules.ecommerce.application.events.ProductCreatedEvent;
import com.example.platform.modules.ecommerce.application.events.StockUpdatedEvent;
import com.example.platform.modules.ecommerce.domain.entities.Product;
import com.example.platform.modules.ecommerce.domain.entities.StockMovement;
import com.example.platform.modules.ecommerce.domain.enums.StockMovementType;
import com.example.platform.modules.ecommerce.domain.exceptions.InsufficientStockException;
import com.example.platform.modules.ecommerce.domain.repositories.ProductRepository;
import com.example.platform.modules.ecommerce.domain.repositories.StockMovementRepository;
import com.example.platform.modules.ecommerce.interfaces.dtos.CreateProductRequest;
import com.example.platform.modules.ecommerce.interfaces.dtos.UpdateProductRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ApplicationEventPublisher eventPublisher;

    public Product create(CreateProductRequest request) {
        Product product = Product.builder()
            .name(request.name())
            .description(request.description())
            .price(request.price())
            .categoryId(request.categoryId())
            .imageUrl(request.imageUrl())
            .sku(request.sku())
            .stockQuantity(request.stockQuantity())
            .minStockQuantity(request.minStockQuantity() != null ? request.minStockQuantity() : 0)
            .enabled(true)
            .build();

        product = productRepository.save(product);

        if (request.stockQuantity() > 0) {
            StockMovement movement = StockMovement.builder()
                .productId(product.getId())
                .quantity(request.stockQuantity())
                .type(StockMovementType.INBOUND)
                .referenceType("INITIAL")
                .build();
            stockMovementRepository.save(movement);
        }

        eventPublisher.publishEvent(new ProductCreatedEvent(product.getId(), product.getName(), product.getSku()));

        return product;
    }

    public Product update(UUID id, UpdateProductRequest request) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found"));

        if (request.name() != null) product.setName(request.name());
        if (request.description() != null) product.setDescription(request.description());
        if (request.price() != null) product.setPrice(request.price());
        if (request.categoryId() != null) product.setCategoryId(request.categoryId());
        if (request.imageUrl() != null) product.setImageUrl(request.imageUrl());
        if (request.sku() != null) product.setSku(request.sku());
        if (request.minStockQuantity() != null) product.setMinStockQuantity(request.minStockQuantity());
        if (request.enabled() != null) product.setEnabled(request.enabled());

        return productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public List<Product> list() {
        return productRepository.findByEnabledTrue();
    }

    @Transactional(readOnly = true)
    public Product getById(UUID id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public void delete(UUID id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setEnabled(false);
        productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public List<Product> listAll() {
        return productRepository.findAll();
    }

    public void adjustStock(UUID productId, int quantity, StockMovementType type, String refType, String refId) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found"));

        int stockChange;
        switch (type) {
            case INBOUND:
            case RETURN:
                stockChange = quantity;
                break;
            case OUTBOUND:
                if (product.getStockQuantity() < quantity) {
                    throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
                }
                stockChange = -quantity;
                break;
            case ADJUSTMENT:
                stockChange = quantity - product.getStockQuantity();
                break;
            default:
                throw new IllegalArgumentException("Invalid stock movement type: " + type);
        }

        product.setStockQuantity(product.getStockQuantity() + stockChange);
        productRepository.save(product);

        StockMovement movement = StockMovement.builder()
            .productId(productId)
            .quantity(quantity)
            .type(type)
            .referenceType(refType)
            .referenceId(refId)
            .build();
        stockMovementRepository.save(movement);

        eventPublisher.publishEvent(new StockUpdatedEvent(productId, stockChange, type.name()));
    }
}
