package com.ecm.clot_api.dto.brand;

import jakarta.validation.constraints.NotBlank;

public record BrandRequest(
        @NotBlank(message = "Brand name is required")
        String brandName
) {
}
