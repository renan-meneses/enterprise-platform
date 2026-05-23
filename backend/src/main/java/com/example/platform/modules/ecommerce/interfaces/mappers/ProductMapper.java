package com.example.platform.modules.ecommerce.interfaces.mappers;

import com.example.platform.modules.ecommerce.domain.entities.Product;
import com.example.platform.modules.ecommerce.interfaces.dtos.ProductResponse;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getPrice(),
            product.getCategoryId(),
            product.getImageUrl(),
            product.getSku(),
            product.getStockQuantity(),
            product.getMinStockQuantity(),
            product.isEnabled(),
            product.getCreatedAt(),
            product.getUpdatedAt()
        );
    }
}
