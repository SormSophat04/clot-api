package com.ecm.clot_api.service;

import com.ecm.clot_api.dto.product.ProductImageResponse;

import java.util.List;

public interface ProductImageService {

    ProductImageResponse uploadImage(Long productId, byte[] imageData, String mimeType);

    List<ProductImageResponse> getAllImagesByProduct(Long productId);

    ProductImageResponse getImageById(Long imageId);

    byte[] getImageDataById(Long imageId);

    void deleteImage(Long imageId);

    void deleteAllImagesByProduct(Long productId);
}
