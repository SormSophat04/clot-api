package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.dto.color.ColorRequest;
import com.ecm.clot_api.dto.color.ColorResponse;
import com.ecm.clot_api.entity.Color;
import com.ecm.clot_api.mapper.ColorMapper;
import com.ecm.clot_api.repository.ColorRepository;
import com.ecm.clot_api.service.ColorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ColorServiceImpl implements ColorService {

    private final ColorRepository colorRepository;
    private final ColorMapper colorMapper;

    @Override
    public ColorResponse createColor(ColorRequest colorRequest) {
        if (colorRepository.existsByColorNameIgnoreCase(colorRequest.colorName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Color already exists");
        }

        Color color = colorMapper.toEntity(colorRequest);
        Color savedColor = colorRepository.save(color);
        return colorMapper.toResponse(savedColor);
    }

    @Override
    public ColorResponse getColorById(Long colorId) {
        Color color = colorRepository.findById(colorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Color not found"));
        return colorMapper.toResponse(color);
    }

    @Override
    public List<ColorResponse> getAllColors() {
        return colorRepository.findAll().stream()
                .map(colorMapper::toResponse).toList();
    }

    @Override
    public ColorResponse updateColor(Long colorId, ColorRequest colorRequest) {
        Color color = colorRepository.findById(colorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Color not found"));

        if (!color.getColorName().equalsIgnoreCase(colorRequest.colorName()) &&
            colorRepository.existsByColorNameIgnoreCase(colorRequest.colorName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Color name already exists");
        }

        colorMapper.updateEntityFromRequest(colorRequest, color);
        Color updatedColor = colorRepository.save(color);
        return colorMapper.toResponse(updatedColor);
    }

    @Override
    public void deleteColor(Long colorId) {
        if (!colorRepository.existsById(colorId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Color not found");
        }
        colorRepository.deleteById(colorId);
    }
}
