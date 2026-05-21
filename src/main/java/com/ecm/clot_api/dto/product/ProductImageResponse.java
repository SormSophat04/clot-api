package com.ecm.clot_api.dto.product;

public record ProductImageResponse(
        Long productImageId,
        Long productId,
        String imageData,
        String mimeType,
        long size
) {
}
