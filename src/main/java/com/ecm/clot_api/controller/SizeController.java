package com.ecm.clot_api.controller;

import com.ecm.clot_api.dto.size.SizeRequest;
import com.ecm.clot_api.dto.size.SizeResponse;
import com.ecm.clot_api.service.SizeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/sizes")
public class SizeController {

    private final SizeService sizeService;

    @PostMapping
    public ResponseEntity<SizeResponse> createSize(@Valid @RequestBody SizeRequest sizeRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sizeService.createSize(sizeRequest));
    }

    @GetMapping("/{sizeId}")
    public ResponseEntity<SizeResponse> getSizeById(@PathVariable Long sizeId) {
        return ResponseEntity.ok(sizeService.getSizeById(sizeId));
    }

    @GetMapping
    public ResponseEntity<List<SizeResponse>> getAllSizes() {
        return ResponseEntity.ok(sizeService.getAllSizes());
    }

    @PutMapping("/{sizeId}")
    public ResponseEntity<SizeResponse> updateSize(
            @PathVariable Long sizeId,
            @Valid @RequestBody SizeRequest sizeRequest) {
        return ResponseEntity.ok(sizeService.updateSize(sizeId, sizeRequest));
    }

    @DeleteMapping("/{sizeId}")
    public ResponseEntity<Void> deleteSize(@PathVariable Long sizeId) {
        sizeService.deleteSize(sizeId);
        return ResponseEntity.noContent().build();
    }
}
