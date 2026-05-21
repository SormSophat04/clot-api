package com.ecm.clot_api.dto.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public record ProductRequest(
        @NotBlank(message = "Product name is required")
        String productName,

        String sku,

        @Positive(message = "Price must be positive")
        BigDecimal price,

        Integer stockQuantity,

        String description,

        List<String> types,

        String type,

        @NotNull(message = "Category is required")
        Long categoryId,

        @NotNull(message = "Brand is required")
        Long brandId,

        List<Long> colorIds,

        List<Long> sizeIds,

        Long colorId,

        Long sizeId
) {
}
