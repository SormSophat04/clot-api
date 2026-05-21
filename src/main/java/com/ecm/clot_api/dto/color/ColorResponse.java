package com.ecm.clot_api.dto.color;

import java.time.LocalDateTime;

public record ColorResponse(
        Long colorId,
        String colorName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
