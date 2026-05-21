package com.ecm.clot_api.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum Permission {
    BRAND_READ("brand:read"),
    BRAND_WRITE("brand:write"),
    CATEGORY_READ("category:read"),
    CATEGORY_WRITE("category:write"),
    COLOR_READ("color:read"),
    COLOR_WRITE("color:write"),
    SIZE_READ("size:read"),
    SIZE_WRITE("size:write"),
    PRODUCT_READ("product:read"),
    PRODUCT_WRITE("product:write"),
    PRODUCT_IMAGE_READ("product-image:read"),
    PRODUCT_IMAGE_WRITE("product-image:write"),
    CART_READ("cart:read"),
    CART_WRITE("cart:write"),
    ADDRESS_READ("address:read"),
    ADDRESS_WRITE("address:write");

    private final String description;
}
