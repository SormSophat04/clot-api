package com.ecm.clot_api.dto.size;

import jakarta.validation.constraints.NotBlank;

public record SizeRequest(
        @NotBlank(message = "Size name is required")
        String sizeName
) {
}
