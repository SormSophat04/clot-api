package com.ecm.clot_api.controller;

import com.ecm.clot_api.dto.color.ColorRequest;
import com.ecm.clot_api.dto.color.ColorResponse;
import com.ecm.clot_api.service.ColorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/colors")
public class ColorController {

    private final ColorService colorService;

    @PostMapping
    public ResponseEntity<ColorResponse> createColor(@Valid @RequestBody ColorRequest colorRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(colorService.createColor(colorRequest));
    }

    @GetMapping("/{colorId}")
    public ResponseEntity<ColorResponse> getColorById(@PathVariable Long colorId) {
        return ResponseEntity.ok(colorService.getColorById(colorId));
    }

    @GetMapping
    public ResponseEntity<List<ColorResponse>> getAllColors() {
        return ResponseEntity.ok(colorService.getAllColors());
    }

    @PutMapping("/{colorId}")
    public ResponseEntity<ColorResponse> updateColor(
            @PathVariable Long colorId,
            @Valid @RequestBody ColorRequest colorRequest) {
        return ResponseEntity.ok(colorService.updateColor(colorId, colorRequest));
    }

    @DeleteMapping("/{colorId}")
    public ResponseEntity<Void> deleteColor(@PathVariable Long colorId) {
        colorService.deleteColor(colorId);
        return ResponseEntity.noContent().build();
    }
}
