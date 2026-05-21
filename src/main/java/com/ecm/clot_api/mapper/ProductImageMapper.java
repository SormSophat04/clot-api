package com.ecm.clot_api.mapper;

import com.ecm.clot_api.dto.product.ProductImageResponse;
import com.ecm.clot_api.entity.ProductImages;
import org.mapstruct.Mapper;
import org.mapstruct.Named;

import java.util.Base64;
import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductImageMapper {

    default ProductImageResponse toResponse(ProductImages productImages) {
        if (productImages == null) return null;
        String mimeType = productImages.getMimeType();
        if (mimeType == null || mimeType.isBlank()) {
            mimeType = productImages.getContentType();
        }
        if (mimeType == null || mimeType.isBlank()) {
            mimeType = "image/jpeg";
        }

        long size;
        if (productImages.getSize() != null) {
            size = productImages.getSize();
        } else if (productImages.getImageSize() != null) {
            size = productImages.getImageSize();
        } else {
            size = productImages.getProductImage() != null ? productImages.getProductImage().length : 0;
        }

        return new ProductImageResponse(
                productImages.getProductImageId(),
                productImages.getProduct() != null ? productImages.getProduct().getProductId() : null,
                encodeToBase64(productImages.getProductImage()),
                mimeType,
                size
        );
    }

    List<ProductImageResponse> toResponseList(List<ProductImages> productImages);

    @Named("encodeToBase64")
    static String encodeToBase64(byte[] imageBytes) {
        if (imageBytes == null || imageBytes.length == 0) {
            return null;
        }
        return Base64.getEncoder().encodeToString(imageBytes);
    }

    @Named("decodeFromBase64")
    static byte[] decodeFromBase64(String base64Image) {
        if (base64Image == null || base64Image.isEmpty()) {
            return new byte[0];
        }
        return Base64.getDecoder().decode(base64Image);
    }
}
