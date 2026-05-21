package com.ecm.clot_api.dto.category;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest(
        @NotBlank(message = "Category name is required")
        String categoryName,

        String image
) {
}
