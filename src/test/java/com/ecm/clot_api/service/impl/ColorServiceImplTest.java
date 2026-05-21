package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.dto.color.ColorRequest;
import com.ecm.clot_api.dto.color.ColorResponse;
import com.ecm.clot_api.entity.Color;
import com.ecm.clot_api.mapper.ColorMapper;
import com.ecm.clot_api.repository.ColorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ColorServiceImplTest {

    @Mock
    private ColorRepository colorRepository;

    @Mock
    private ColorMapper colorMapper;

    @InjectMocks
    private ColorServiceImpl colorService;

    @Test
    void createColorShouldThrowConflictWhenNameAlreadyExists() {
        ColorRequest request = new ColorRequest("Red");
        when(colorRepository.existsByColorNameIgnoreCase("Red")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> colorService.createColor(request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("Color already exists", exception.getReason());
    }

    @Test
    void createColorShouldSaveAndReturnResponse() {
        ColorRequest request = new ColorRequest("Red");
        Color color = new Color();
        color.setColorName("Red");

        Color savedColor = new Color();
        savedColor.setColorId(1L);
        savedColor.setColorName("Red");

        ColorResponse expected = new ColorResponse(1L, "Red", null, null);

        when(colorRepository.existsByColorNameIgnoreCase("Red")).thenReturn(false);
        when(colorMapper.toEntity(request)).thenReturn(color);
        when(colorRepository.save(color)).thenReturn(savedColor);
        when(colorMapper.toResponse(savedColor)).thenReturn(expected);

        ColorResponse actual = colorService.createColor(request);

        assertEquals(expected, actual);
    }

    @Test
    void getColorByIdShouldThrowNotFoundWhenColorDoesNotExist() {
        when(colorRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> colorService.getColorById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void getAllColorsShouldReturnMappedResponses() {
        Color first = new Color();
        first.setColorId(1L);
        first.setColorName("Red");

        Color second = new Color();
        second.setColorId(2L);
        second.setColorName("Blue");

        when(colorRepository.findAll()).thenReturn(List.of(first, second));
        when(colorMapper.toResponse(first)).thenReturn(new ColorResponse(1L, "Red", null, null));
        when(colorMapper.toResponse(second)).thenReturn(new ColorResponse(2L, "Blue", null, null));

        List<ColorResponse> actual = colorService.getAllColors();

        assertEquals(2, actual.size());
    }

    @Test
    void updateColorShouldThrowConflictWhenNewNameAlreadyExists() {
        Color existing = new Color();
        existing.setColorId(1L);
        existing.setColorName("Red");

        ColorRequest request = new ColorRequest("Blue");

        when(colorRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(colorRepository.existsByColorNameIgnoreCase("Blue")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> colorService.updateColor(1L, request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void deleteColorShouldThrowNotFoundWhenColorDoesNotExist() {
        when(colorRepository.existsById(123L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> colorService.deleteColor(123L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}