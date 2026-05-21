package com.ecm.clot_api.dto.category;

import java.time.LocalDateTime;

public record CategoryResponse(
        Long categoryId,
        String categoryName,
        String image,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
