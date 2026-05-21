package com.ecm.clot_api.dto.color;

import jakarta.validation.constraints.NotBlank;

public record ColorRequest(
        @NotBlank(message = "Color name is required")
        String colorName
) {
}
