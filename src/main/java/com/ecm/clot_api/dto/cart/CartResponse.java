package com.ecm.clot_api.dto.cart;

import com.ecm.clot_api.dto.product.ProductResponse;

import java.time.LocalDateTime;

public record CartResponse(
        Long cartId,
        ProductResponse product,
        Integer quantity,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
