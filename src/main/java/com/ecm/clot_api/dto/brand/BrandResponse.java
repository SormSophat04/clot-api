package com.ecm.clot_api.dto.brand;

import java.time.LocalDateTime;

public record BrandResponse(
        Long brandId,
        String brandName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
