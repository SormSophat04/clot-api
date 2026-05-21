package com.ecm.clot_api.dto;

public record AuthResponse(
        String token,
        UserResponse user
) {
}
