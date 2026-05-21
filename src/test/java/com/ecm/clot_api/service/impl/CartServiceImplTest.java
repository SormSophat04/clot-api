package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.dto.cart.CartRequest;
import com.ecm.clot_api.dto.cart.CartResponse;
import com.ecm.clot_api.entity.Cart;
import com.ecm.clot_api.entity.Product;
import com.ecm.clot_api.entity.User;
import com.ecm.clot_api.mapper.CartMapper;
import com.ecm.clot_api.repository.CartRepository;
import com.ecm.clot_api.repository.ProductRepository;
import com.ecm.clot_api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CartMapper cartMapper;

    @InjectMocks
    private CartServiceImpl cartService;

    @Test
    void addToCartShouldThrowNotFoundWhenUserNotExists() {
        CartRequest request = new CartRequest(1L, 2);
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> cartService.addToCart(1L, request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void addToCartShouldThrowConflictWhenProductAlreadyInCart() {
        User user = new User();
        user.setUserId(1L);

        Product product = new Product();
        product.setProductId(1L);

        CartRequest request = new CartRequest(1L, 2);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(cartRepository.existsByUserUserIdAndProductProductId(1L, 1L)).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> cartService.addToCart(1L, request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void updateCartItemShouldThrowNotFoundWhenCartItemNotExists() {
        CartRequest request = new CartRequest(1L, 5);
        when(cartRepository.findByUserUserIdAndProductProductId(1L, 1L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> cartService.updateCartItem(1L, 1L, request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void removeFromCartShouldThrowNotFoundWhenCartItemNotExists() {
        when(cartRepository.existsByUserUserIdAndProductProductId(1L, 1L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> cartService.removeFromCart(1L, 1L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void getCartItemCountShouldReturnCount() {
        when(cartRepository.countByUserUserId(1L)).thenReturn(5L);

        long count = cartService.getCartItemCount(1L);

        assertEquals(5L, count);
    }
}