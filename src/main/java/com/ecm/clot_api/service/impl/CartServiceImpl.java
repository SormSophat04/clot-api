package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.dto.cart.CartRequest;
import com.ecm.clot_api.dto.cart.CartResponse;
import com.ecm.clot_api.entity.Cart;
import com.ecm.clot_api.mapper.CartMapper;
import com.ecm.clot_api.repository.CartRepository;
import com.ecm.clot_api.repository.ProductRepository;
import com.ecm.clot_api.repository.UserRepository;
import com.ecm.clot_api.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartMapper cartMapper;

    @Override
    @Transactional
    public CartResponse addToCart(Long userId, CartRequest cartRequest) {
        Cart cart = new Cart();
        cart.setUser(userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")));
        cart.setProduct(productRepository.findById(cartRequest.productId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found")));
        cart.setQuantity(cartRequest.quantity());

        if (cartRepository.existsByUserUserIdAndProductProductId(userId, cartRequest.productId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Product already in cart");
        }

        Cart savedCart = cartRepository.save(cart);
        return cartMapper.toResponse(savedCart);
    }

    @Override
    @Transactional
    public CartResponse updateCartItem(Long userId, Long productId, CartRequest cartRequest) {
        Cart cart = cartRepository.findByUserUserIdAndProductProductId(userId, productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found"));

        cart.setQuantity(cartRequest.quantity());
        Cart updatedCart = cartRepository.save(cart);
        return cartMapper.toResponse(updatedCart);
    }

    @Override
    public List<CartResponse> getCartItems(Long userId) {
        return cartRepository.findByUserUserId(userId).stream()
                .map(cartMapper::toResponse).toList();
    }

    @Override
    public CartResponse getCartItem(Long userId, Long productId) {
        Cart cart = cartRepository.findByUserUserIdAndProductProductId(userId, productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found"));
        return cartMapper.toResponse(cart);
    }

    @Override
    @Transactional
    public void removeFromCart(Long userId, Long productId) {
        if (!cartRepository.existsByUserUserIdAndProductProductId(userId, productId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found");
        }
        cartRepository.deleteByUserUserIdAndProductProductId(userId, productId);
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        cartRepository.deleteByUserUserId(userId);
    }

    @Override
    public long getCartItemCount(Long userId) {
        return cartRepository.countByUserUserId(userId);
    }
}
