package com.ecm.clot_api.dto;

import java.util.Set;

public record UserResponse(
        Long userId,
        String username,
        String phone,
        String email,
        Set<String> roles
) {
}
