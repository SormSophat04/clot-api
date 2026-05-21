package com.ecm.clot_api.controller;

import com.ecm.clot_api.dto.product.ProductImageResponse;
import com.ecm.clot_api.exception.InvalidFileException;
import com.ecm.clot_api.service.ProductImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/products/{productId}/images")
public class ProductImageController {

    private final ProductImageService productImageService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductImageResponse> uploadImage(
            @PathVariable Long productId,
            @RequestParam("image") MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("Image file is required");
        }

        String mimeType = file.getContentType() != null ? file.getContentType() : "";
        if (!mimeType.startsWith("image/")) {
            throw new InvalidFileException("Only image files are allowed");
        }

        final byte[] imageData;
        try {
            imageData = file.getBytes();
        } catch (IOException ex) {
            throw new InvalidFileException("Failed to read uploaded image");
        }

        ProductImageResponse response = productImageService.uploadImage(productId, imageData, mimeType);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ProductImageResponse>> getAllImages(@PathVariable Long productId) {
        return ResponseEntity.ok(productImageService.getAllImagesByProduct(productId));
    }

    @GetMapping("/{imageId}")
    public ResponseEntity<ProductImageResponse> getImageById(@PathVariable Long imageId) {
        return ResponseEntity.ok(productImageService.getImageById(imageId));
    }

    @GetMapping("/{imageId}/raw")
    public ResponseEntity<byte[]> getImageData(@PathVariable Long imageId) {
        byte[] imageData = productImageService.getImageDataById(imageId);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(imageData);
    }

    @DeleteMapping("/{imageId}")
    public ResponseEntity<Void> deleteImage(@PathVariable Long imageId) {
        productImageService.deleteImage(imageId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAllImages(@PathVariable Long productId) {
        productImageService.deleteAllImagesByProduct(productId);
        return ResponseEntity.noContent().build();
    }
}
