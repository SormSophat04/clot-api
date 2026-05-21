package com.ecm.clot_api.dto.product;

import jakarta.validation.constraints.NotNull;

public record ProductImageRequest(
        @NotNull(message = "Product ID is required")
        Long productId,

        @NotNull(message = "Image data is required")
        byte[] imageData
) {
}
