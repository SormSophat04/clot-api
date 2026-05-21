package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.dto.product.ProductImageResponse;
import com.ecm.clot_api.entity.Product;
import com.ecm.clot_api.entity.ProductImages;
import com.ecm.clot_api.exception.InvalidFileException;
import com.ecm.clot_api.mapper.ProductImageMapper;
import com.ecm.clot_api.repository.ProductImageRepository;
import com.ecm.clot_api.repository.ProductRepository;
import com.ecm.clot_api.service.ProductImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductImageServiceImpl implements ProductImageService {

    private final ProductImageRepository productImageRepository;
    private final ProductRepository productRepository;
    private final ProductImageMapper productImageMapper;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public ProductImageResponse uploadImage(Long productId, byte[] imageData, String mimeType) {
        if (imageData == null || imageData.length == 0) {
            throw new InvalidFileException("Image content is empty");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        ProductImages productImage = new ProductImages();
        productImage.setProduct(product);
        productImage.setProductImage(imageData);
        String normalizedMimeType = (mimeType == null || mimeType.isBlank()) ? "image/jpeg" : mimeType;
        long normalizedSize = imageData.length;
        productImage.setMimeType(normalizedMimeType);
        productImage.setContentType(normalizedMimeType);
        productImage.setSize(normalizedSize);
        productImage.setImageSize(normalizedSize);

        try {
            ProductImages savedImage = productImageRepository.save(productImage);
            return productImageMapper.toResponse(savedImage);
        } catch (DataAccessException ex) {
            String detail = ex.getMostSpecificCause() != null
                    ? ex.getMostSpecificCause().getMessage()
                    : ex.getMessage();
            log.warn("JPA image save failed, trying JDBC fallback. Cause: {}", detail);

            try {
                return saveWithJdbcFallback(productId, imageData, normalizedMimeType);
            } catch (Exception fallbackEx) {
                String fallbackDetail = fallbackEx.getMessage() != null
                        ? fallbackEx.getMessage()
                        : "unknown fallback failure";
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Failed to persist product image. Root cause: " + detail + " | fallback: " + fallbackDetail,
                        fallbackEx
                );
            }
        }
    }

    @Override
    public List<ProductImageResponse> getAllImagesByProduct(Long productId) {
        try {
            List<ProductImages> images = productImageRepository.findByProductProductId(productId);
            return productImageMapper.toResponseList(images);
        } catch (DataAccessException ex) {
            return readAllImagesWithJdbcFallback(productId);
        }
    }

    @Override
    public ProductImageResponse getImageById(Long imageId) {
        ProductImages productImage = productImageRepository.findById(imageId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found"));
        return productImageMapper.toResponse(productImage);
    }

    @Override
    public byte[] getImageDataById(Long imageId) {
        ProductImages productImage = productImageRepository.findById(imageId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found"));
        return productImage.getProductImage();
    }

    @Override
    public void deleteImage(Long imageId) {
        if (!productImageRepository.existsById(imageId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found");
        }
        productImageRepository.deleteById(imageId);
    }

    @Override
    public void deleteAllImagesByProduct(Long productId) {
        productImageRepository.deleteByProductProductId(productId);
    }

    private ProductImageResponse saveWithJdbcFallback(Long productId, byte[] imageData, String mimeType) {
        List<String> existingColumns = jdbcTemplate.queryForList(
                """
                        SELECT column_name
                        FROM information_schema.columns
                        WHERE table_schema = 'public' AND table_name = 'product_images'
                        """,
                String.class
        );
        Set<String> columns = new HashSet<>(existingColumns);

        if (!columns.contains("product_image_id")
                || !columns.contains("product_id")
                || !columns.contains("product_image")) {
            throw new IllegalStateException("Missing required columns in product_images table");
        }

        Long nextId = jdbcTemplate.queryForObject(
                "SELECT COALESCE(MAX(product_image_id), 0) + 1 FROM product_images",
                Long.class
        );
        long imageSize = imageData.length;

        List<String> insertColumns = new ArrayList<>();
        List<Object> values = new ArrayList<>();

        insertColumns.add("product_image_id");
        values.add(nextId);
        insertColumns.add("product_id");
        values.add(productId);
        insertColumns.add("product_image");
        values.add(imageData);

        if (columns.contains("mime_type")) {
            insertColumns.add("mime_type");
            values.add(mimeType);
        }
        if (columns.contains("content_type")) {
            insertColumns.add("content_type");
            values.add(mimeType);
        }
        if (columns.contains("size")) {
            insertColumns.add("size");
            values.add(imageSize);
        }
        if (columns.contains("image_size")) {
            insertColumns.add("image_size");
            values.add(imageSize);
        }

        String placeholders = String.join(", ", insertColumns.stream().map(col -> "?").toList());
        String sql = "INSERT INTO product_images (" + String.join(", ", insertColumns) + ") VALUES (" + placeholders + ")";
        jdbcTemplate.update(sql, values.toArray());

        return new ProductImageResponse(
                nextId,
                productId,
                Base64.getEncoder().encodeToString(imageData),
                mimeType,
                imageSize
        );
    }

    private List<ProductImageResponse> readAllImagesWithJdbcFallback(Long productId) {
        List<String> existingColumns = jdbcTemplate.queryForList(
                """
                        SELECT column_name
                        FROM information_schema.columns
                        WHERE table_schema = 'public' AND table_name = 'product_images'
                        """,
                String.class
        );
        Set<String> columns = new HashSet<>(existingColumns);

        if (!columns.contains("product_image_id")
                || !columns.contains("product_id")
                || !columns.contains("product_image")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Missing required columns in product_images table"
            );
        }

        final String mimeTypeSelect;
        if (columns.contains("mime_type")) {
            mimeTypeSelect = "mime_type";
        } else if (columns.contains("content_type")) {
            mimeTypeSelect = "content_type";
        } else {
            mimeTypeSelect = "'image/jpeg'";
        }

        final String sizeSelect;
        if (columns.contains("size")) {
            sizeSelect = "size";
        } else if (columns.contains("image_size")) {
            sizeSelect = "image_size";
        } else {
            sizeSelect = "octet_length(product_image)";
        }

        String sql = "SELECT product_image_id, product_id, product_image, " +
                mimeTypeSelect + " AS resolved_mime_type, " +
                sizeSelect + " AS resolved_size " +
                "FROM product_images WHERE product_id = ? ORDER BY product_image_id";

        return jdbcTemplate.query(sql, ps -> ps.setLong(1, productId), (rs, rowNum) -> {
            byte[] imageBytes = rs.getBytes("product_image");
            String mimeType = rs.getString("resolved_mime_type");
            if (mimeType == null || mimeType.isBlank()) {
                mimeType = "image/jpeg";
            }

            long size = rs.getLong("resolved_size");
            if (size <= 0 && imageBytes != null) {
                size = imageBytes.length;
            }

            return new ProductImageResponse(
                    rs.getLong("product_image_id"),
                    rs.getLong("product_id"),
                    imageBytes != null ? Base64.getEncoder().encodeToString(imageBytes) : null,
                    mimeType,
                    size
            );
        });
    }
}
