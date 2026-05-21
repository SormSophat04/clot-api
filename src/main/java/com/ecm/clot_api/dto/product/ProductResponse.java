package com.ecm.clot_api.dto.product;

import com.ecm.clot_api.dto.brand.BrandResponse;
import com.ecm.clot_api.dto.category.CategoryResponse;
import com.ecm.clot_api.dto.color.ColorResponse;
import com.ecm.clot_api.dto.size.SizeResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProductResponse(
        Long productId,
        String productName,
        String sku,
        BigDecimal price,
        Integer stockQuantity,
        String description,
        List<String> types,
        CategoryResponse category,
        BrandResponse brand,
        List<ColorResponse> colors,
        List<SizeResponse> sizes,
        List<String> images,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
