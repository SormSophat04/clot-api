package com.ecm.clot_api.dto.size;

import java.time.LocalDateTime;

public record SizeResponse(
        Long sizeId,
        String sizeName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
