package com.ecm.clot_api.enums;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Set;
import java.util.stream.Collectors;

import static com.ecm.clot_api.enums.Permission.*;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum Role {

    ADMIN(Set.of(
        BRAND_READ, BRAND_WRITE,
        CATEGORY_READ, CATEGORY_WRITE,
        COLOR_READ, COLOR_WRITE,
        SIZE_READ, SIZE_WRITE,
        PRODUCT_READ, PRODUCT_WRITE,
        PRODUCT_IMAGE_READ, PRODUCT_IMAGE_WRITE,
        CART_READ, CART_WRITE,
        ADDRESS_READ, ADDRESS_WRITE
    )),
    USER(Set.of(
            BRAND_READ,
            CATEGORY_READ,
            COLOR_READ,
            SIZE_READ,
            PRODUCT_READ,
            PRODUCT_IMAGE_READ,
            CART_READ,
            CART_WRITE,
            ADDRESS_READ,
            ADDRESS_WRITE
    ));

    private final Set<Permission> permissions;

    public Set<SimpleGrantedAuthority> grantedAuthorities() {
    return permissions.stream()
            .map(permission ->
                    new SimpleGrantedAuthority(permission.getDescription())).collect(Collectors.toSet());
    }
}
