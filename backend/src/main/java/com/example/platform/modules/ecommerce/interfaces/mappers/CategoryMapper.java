package com.example.platform.modules.ecommerce.interfaces.mappers;

import com.example.platform.modules.ecommerce.domain.entities.Category;
import com.example.platform.modules.ecommerce.interfaces.dtos.CategoryResponse;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
            category.getId(),
            category.getName(),
            category.getDescription(),
            category.isEnabled(),
            category.getCreatedAt(),
            category.getUpdatedAt()
        );
    }
}
