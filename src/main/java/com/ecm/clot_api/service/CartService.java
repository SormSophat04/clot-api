package com.ecm.clot_api.service;

import com.ecm.clot_api.dto.cart.CartRequest;
import com.ecm.clot_api.dto.cart.CartResponse;

import java.util.List;

public interface CartService {

    CartResponse addToCart(Long userId, CartRequest cartRequest);

    CartResponse updateCartItem(Long userId, Long productId, CartRequest cartRequest);

    List<CartResponse> getCartItems(Long userId);

    CartResponse getCartItem(Long userId, Long productId);

    void removeFromCart(Long userId, Long productId);

    void clearCart(Long userId);

    long getCartItemCount(Long userId);
}
