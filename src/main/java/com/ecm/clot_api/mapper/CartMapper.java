package com.ecm.clot_api.mapper;

import com.ecm.clot_api.dto.cart.CartRequest;
import com.ecm.clot_api.dto.cart.CartResponse;
import com.ecm.clot_api.entity.Cart;
import com.ecm.clot_api.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring", uses = {ProductMapper.class})
public interface CartMapper {

    @Mapping(target = "product", source = "productId", qualifiedByName = "mapProductId")
    Cart toEntity(CartRequest request);

    @Mapping(target = "product", source = "cart.product")
    @Mapping(target = "createdAt", source = "cart.createAt")
    @Mapping(target = "updatedAt", source = "cart.updateAt")
    CartResponse toResponse(Cart cart);

    @Named("mapProductId")
    default Product mapProductId(Long productId) {
        if (productId == null) return null;
        Product product = new Product();
        product.setProductId(productId);
        return product;
    }
}
