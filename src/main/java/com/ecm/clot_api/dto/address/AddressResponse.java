package com.ecm.clot_api.dto.address;

import java.time.LocalDateTime;

public record AddressResponse(
        Long addressId,
        Long userId,
        String streetAddress,
        String addressLine2,
        String city,
        String state,
        String postalCode,
        String country,
        Double latitude,
        Double longitude,
        Boolean isDefault,
        String fullAddress,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
