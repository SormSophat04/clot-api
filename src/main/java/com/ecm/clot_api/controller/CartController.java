package com.ecm.clot_api.controller;

import com.ecm.clot_api.dto.cart.CartRequest;
import com.ecm.clot_api.dto.cart.CartResponse;
import com.ecm.clot_api.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/users/{userId}/cart")
public class CartController {

    private final CartService cartService;

    @PostMapping
    public ResponseEntity<CartResponse> addToCart(
            @PathVariable Long userId,
            @Valid @RequestBody CartRequest cartRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cartService.addToCart(userId, cartRequest));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<CartResponse> updateCartItem(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @Valid @RequestBody CartRequest cartRequest) {
        return ResponseEntity.ok(cartService.updateCartItem(userId, productId, cartRequest));
    }

    @GetMapping
    public ResponseEntity<List<CartResponse>> getCartItems(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.getCartItems(userId));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<CartResponse> getCartItem(
            @PathVariable Long userId,
            @PathVariable Long productId) {
        return ResponseEntity.ok(cartService.getCartItem(userId, productId));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> removeFromCart(
            @PathVariable Long userId,
            @PathVariable Long productId) {
        cartService.removeFromCart(userId, productId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getCartItemCount(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.getCartItemCount(userId));
    }
}
