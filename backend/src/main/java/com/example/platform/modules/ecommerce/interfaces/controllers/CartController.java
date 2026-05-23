package com.example.platform.modules.ecommerce.interfaces.controllers;

import com.example.platform.modules.ecommerce.application.services.CartService;
import com.example.platform.modules.ecommerce.domain.entities.Cart;
import com.example.platform.modules.ecommerce.interfaces.dtos.AddCartItemRequest;
import com.example.platform.modules.ecommerce.interfaces.dtos.CartResponse;
import com.example.platform.modules.ecommerce.interfaces.mappers.CartMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final CartMapper cartMapper;

    @GetMapping
    public ResponseEntity<CartResponse> getCart(@RequestHeader("X-UserId") UUID userId) {
        Cart cart = cartService.getOrCreateCart(userId);
        return ResponseEntity.ok(cartMapper.toResponse(cart));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(
            @RequestHeader("X-UserId") UUID userId,
            @Valid @RequestBody AddCartItemRequest request) {
        Cart cart = cartService.addItem(userId, request.productId(), request.quantity());
        return ResponseEntity.ok(cartMapper.toResponse(cart));
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> updateItemQuantity(
            @RequestHeader("X-UserId") UUID userId,
            @PathVariable UUID itemId,
            @RequestParam int quantity) {
        Cart cart = cartService.updateItemQuantity(userId, itemId, quantity);
        return ResponseEntity.ok(cartMapper.toResponse(cart));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> removeItem(
            @RequestHeader("X-UserId") UUID userId,
            @PathVariable UUID itemId) {
        Cart cart = cartService.removeItem(userId, itemId);
        return ResponseEntity.ok(cartMapper.toResponse(cart));
    }

    @PostMapping("/clear")
    public ResponseEntity<Void> clearCart(@RequestHeader("X-UserId") UUID userId) {
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }
}
