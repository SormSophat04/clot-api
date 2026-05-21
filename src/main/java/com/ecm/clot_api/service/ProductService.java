package com.ecm.clot_api.service;

import com.ecm.clot_api.dto.product.ProductRequest;
import com.ecm.clot_api.dto.product.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {

    ProductResponse createProduct(ProductRequest productRequest);

    ProductResponse getProductById(Long productId);

    Page<ProductResponse> getAllProducts(Pageable pageable);

    List<ProductResponse> getProductsByBrand(Long brandId);

    List<ProductResponse> getProductsByColor(Long colorId);

    List<ProductResponse> getProductsBySize(Long sizeId);

    List<ProductResponse> getProductsByCategory(Long categoryId);

    List<ProductResponse> filterProducts(List<Long> colorIds, List<Long> sizeIds);

    List<ProductResponse> searchProductsByName(String productName);

    ProductResponse updateProduct(Long productId, ProductRequest productRequest);

    void deleteProduct(Long productId);
}
