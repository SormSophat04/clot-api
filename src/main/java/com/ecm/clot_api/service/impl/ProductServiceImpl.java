package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.dto.product.ProductRequest;
import com.ecm.clot_api.dto.product.ProductResponse;
import com.ecm.clot_api.entity.Color;
import com.ecm.clot_api.entity.Product;
import com.ecm.clot_api.entity.Size;
import com.ecm.clot_api.mapper.ProductMapper;
import com.ecm.clot_api.repository.BrandRepository;
import com.ecm.clot_api.repository.CartRepository;
import com.ecm.clot_api.repository.CategoryRepository;
import com.ecm.clot_api.repository.ColorRepository;
import com.ecm.clot_api.repository.ProductImageRepository;
import com.ecm.clot_api.repository.ProductRepository;
import com.ecm.clot_api.repository.SizeRepository;
import com.ecm.clot_api.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private static final Set<String> ALLOWED_TYPES = Set.of("men", "women", "kids");

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final CartRepository cartRepository;
    private final ProductImageRepository productImageRepository;
    private final ColorRepository colorRepository;
    private final SizeRepository sizeRepository;
    private final ProductMapper productMapper;

    @Override
    public ProductResponse createProduct(ProductRequest productRequest) {
        Product product = new Product();
        product.setProductName(productRequest.productName());
        product.setSku(productRequest.sku());
        product.setPrice(productRequest.price());
        product.setStockQuantity(productRequest.stockQuantity() != null ? productRequest.stockQuantity() : 0);
        product.setDescription(productRequest.description());
        product.setTypes(normalizeTypes(productRequest.types(), productRequest.type()));
        product.setCategory(categoryRepository.findById(productRequest.categoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found")));
        product.setBrand(brandRepository.findById(productRequest.brandId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found")));
        product.setColors(resolveColors(collectSelectionIds(productRequest.colorIds(), productRequest.colorId())));
        product.setSizes(resolveSizes(collectSelectionIds(productRequest.sizeIds(), productRequest.sizeId())));

        Product savedProduct = productRepository.save(product);
        return productMapper.toResponse(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable).map(productMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByBrand(Long brandId) {
        return productRepository.findByBrandBrandId(brandId).stream()
                .map(productMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByColor(Long colorId) {
        return productRepository.findDistinctByColorsColorId(colorId).stream()
                .map(productMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsBySize(Long sizeId) {
        return productRepository.findDistinctBySizesSizeId(sizeId).stream()
                .map(productMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryCategoryId(categoryId).stream()
                .map(productMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> filterProducts(List<Long> colorIds, List<Long> sizeIds) {
        List<Long> normalizedColorIds = normalizeIds(colorIds);
        List<Long> normalizedSizeIds = normalizeIds(sizeIds);

        List<Product> products;
        if (!normalizedColorIds.isEmpty() && !normalizedSizeIds.isEmpty()) {
            products = productRepository.findDistinctByColorsColorIdInAndSizesSizeIdIn(normalizedColorIds, normalizedSizeIds);
        } else if (!normalizedColorIds.isEmpty()) {
            products = productRepository.findDistinctByColorsColorIdIn(normalizedColorIds);
        } else if (!normalizedSizeIds.isEmpty()) {
            products = productRepository.findDistinctBySizesSizeIdIn(normalizedSizeIds);
        } else {
            products = productRepository.findAll();
        }

        return products.stream()
                .map(productMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> searchProductsByName(String productName) {
        return productRepository.searchByName(productName).stream()
                .map(productMapper::toResponse).toList();
    }

    @Override
    public ProductResponse updateProduct(Long productId, ProductRequest productRequest) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        product.setProductName(productRequest.productName());
        product.setSku(productRequest.sku());
        product.setPrice(productRequest.price());
        product.setStockQuantity(productRequest.stockQuantity() != null ? productRequest.stockQuantity() : 0);
        product.setDescription(productRequest.description());
        product.setTypes(normalizeTypes(productRequest.types(), productRequest.type()));
        product.setCategory(categoryRepository.findById(productRequest.categoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found")));
        product.setBrand(brandRepository.findById(productRequest.brandId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found")));
        product.setColors(resolveColors(collectSelectionIds(productRequest.colorIds(), productRequest.colorId())));
        product.setSizes(resolveSizes(collectSelectionIds(productRequest.sizeIds(), productRequest.sizeId())));

        Product updatedProduct = productRepository.save(product);
        return productMapper.toResponse(updatedProduct);
    }

    @Override
    @Transactional
    public void deleteProduct(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }

        // Remove cart rows that still reference this product to avoid FK violations on delete.
        cartRepository.deleteByProductProductId(productId);
        // Remove product image rows first for schemas without cascading FK deletes.
        productImageRepository.deleteByProductProductId(productId);

        productRepository.deleteById(productId);
    }

    private List<Long> normalizeIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return ids.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private List<Long> collectSelectionIds(List<Long> ids, Long singleId) {
        if (singleId == null) {
            return normalizeIds(ids);
        }
        if (ids == null || ids.isEmpty()) {
            return List.of(singleId);
        }
        return normalizeIds(
                java.util.stream.Stream.concat(ids.stream(), java.util.stream.Stream.of(singleId))
                        .toList()
        );
    }

    private Set<Color> resolveColors(List<Long> colorIds) {
        List<Long> normalizedIds = normalizeIds(colorIds);
        if (normalizedIds.isEmpty()) {
            return Set.of();
        }

        List<Color> colors = colorRepository.findAllById(normalizedIds);
        if (colors.size() != normalizedIds.size()) {
            Set<Long> foundIds = new HashSet<>();
            for (Color color : colors) {
                foundIds.add(color.getColorId());
            }
            List<Long> missingIds = normalizedIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .toList();
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Color not found for ids: " + missingIds);
        }

        return new HashSet<>(colors);
    }

    private Set<Size> resolveSizes(List<Long> sizeIds) {
        List<Long> normalizedIds = normalizeIds(sizeIds);
        if (normalizedIds.isEmpty()) {
            return Set.of();
        }

        List<Size> sizes = sizeRepository.findAllById(normalizedIds);
        if (sizes.size() != normalizedIds.size()) {
            Set<Long> foundIds = new HashSet<>();
            for (Size size : sizes) {
                foundIds.add(size.getSizeId());
            }
            List<Long> missingIds = normalizedIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .toList();
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Size not found for ids: " + missingIds);
        }

        return new HashSet<>(sizes);
    }

    private Set<String> normalizeTypes(List<String> types, String singleType) {
        Set<String> normalizedTypes = new HashSet<>();

        if (types != null) {
            for (String type : types) {
                if (type == null) {
                    continue;
                }
                normalizedTypes.add(normalizeTypeValue(type));
            }
        }

        if (singleType != null) {
            normalizedTypes.add(normalizeTypeValue(singleType));
        }

        if (normalizedTypes.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one product type is required. Allowed values: men, women, kids"
            );
        }

        return normalizedTypes;
    }

    private String normalizeTypeValue(String rawType) {
        String normalized = rawType.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Product type cannot be blank. Allowed values: men, women, kids"
            );
        }

        if ("male".equals(normalized)) {
            normalized = "men";
        } else if ("female".equals(normalized)) {
            normalized = "women";
        }

        if (!ALLOWED_TYPES.contains(normalized)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid product type '" + rawType + "'. Allowed values: men, women, kids"
            );
        }

        return normalized;
    }
}
