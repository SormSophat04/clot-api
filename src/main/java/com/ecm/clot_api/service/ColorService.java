package com.ecm.clot_api.service;

import com.ecm.clot_api.dto.color.ColorRequest;
import com.ecm.clot_api.dto.color.ColorResponse;

import java.util.List;

public interface ColorService {

    ColorResponse createColor(ColorRequest colorRequest);

    ColorResponse getColorById(Long colorId);

    List<ColorResponse> getAllColors();

    ColorResponse updateColor(Long colorId, ColorRequest colorRequest);

    void deleteColor(Long colorId);
}
