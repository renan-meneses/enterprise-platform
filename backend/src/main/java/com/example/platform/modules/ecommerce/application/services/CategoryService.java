package com.example.platform.modules.ecommerce.application.services;

import com.example.platform.modules.ecommerce.domain.entities.Category;
import com.example.platform.modules.ecommerce.domain.repositories.CategoryRepository;
import com.example.platform.modules.ecommerce.domain.repositories.ProductRepository;
import com.example.platform.modules.ecommerce.interfaces.dtos.CreateCategoryRequest;
import com.example.platform.modules.ecommerce.interfaces.dtos.UpdateCategoryRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public Category create(CreateCategoryRequest request) {
        Category category = Category.builder()
            .name(request.name())
            .description(request.description())
            .enabled(true)
            .build();

        return categoryRepository.save(category);
    }

    public Category update(UUID id, UpdateCategoryRequest request) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found"));

        if (request.name() != null) category.setName(request.name());
        if (request.description() != null) category.setDescription(request.description());
        if (request.enabled() != null) category.setEnabled(request.enabled());

        return categoryRepository.save(category);
    }

    @Transactional(readOnly = true)
    public List<Category> list() {
        return categoryRepository.findByEnabledTrue();
    }

    @Transactional(readOnly = true)
    public List<Category> listAll() {
        return categoryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Category getById(UUID id) {
        return categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found"));
    }

    public void delete(UUID id) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found"));

        if (!productRepository.findByCategoryId(id).isEmpty()) {
            throw new RuntimeException("Cannot delete category with linked products");
        }

        categoryRepository.delete(category);
    }
}
