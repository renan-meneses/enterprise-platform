package com.example.platform.modules.ecommerce.application.services;

import com.example.platform.modules.ecommerce.domain.entities.Cart;
import com.example.platform.modules.ecommerce.domain.entities.CartItem;
import com.example.platform.modules.ecommerce.domain.entities.Product;
import com.example.platform.modules.ecommerce.domain.repositories.CartRepository;
import com.example.platform.modules.ecommerce.domain.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public Cart getOrCreateCart(UUID userId) {
        return cartRepository.findByUserId(userId)
            .orElseGet(() -> {
                Cart cart = Cart.builder()
                    .userId(userId)
                    .build();
                return cartRepository.save(cart);
            });
    }

    public Cart addItem(UUID userId, UUID productId, int quantity) {
        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new RuntimeException("Product not found"));

        cart.getItems().stream()
            .filter(item -> item.getProductId().equals(productId))
            .findFirst()
            .ifPresentOrElse(
                item -> item.setQuantity(item.getQuantity() + quantity),
                () -> {
                    CartItem item = CartItem.builder()
                        .productId(productId)
                        .productName(product.getName())
                        .unitPrice(product.getPrice())
                        .quantity(quantity)
                        .cart(cart)
                        .build();
                    cart.getItems().add(item);
                }
            );

        return cartRepository.save(cart);
    }

    public Cart removeItem(UUID userId, UUID cartItemId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().removeIf(item -> item.getId().equals(cartItemId));
        return cartRepository.save(cart);
    }

    public Cart updateItemQuantity(UUID userId, UUID cartItemId, int quantity) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().stream()
            .filter(item -> item.getId().equals(cartItemId))
            .findFirst()
            .ifPresent(item -> item.setQuantity(quantity));
        return cartRepository.save(cart);
    }

    public void clearCart(UUID userId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().clear();
        cartRepository.save(cart);
    }
}
