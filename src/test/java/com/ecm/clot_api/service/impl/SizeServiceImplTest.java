package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.dto.size.SizeRequest;
import com.ecm.clot_api.dto.size.SizeResponse;
import com.ecm.clot_api.entity.Size;
import com.ecm.clot_api.mapper.SizeMapper;
import com.ecm.clot_api.repository.SizeRepository;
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
class SizeServiceImplTest {

    @Mock
    private SizeRepository sizeRepository;

    @Mock
    private SizeMapper sizeMapper;

    @InjectMocks
    private SizeServiceImpl sizeService;

    @Test
    void createSizeShouldThrowConflictWhenNameAlreadyExists() {
        SizeRequest request = new SizeRequest("M");
        when(sizeRepository.existsBySizeNameIgnoreCase("M")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> sizeService.createSize(request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void createSizeShouldSaveAndReturnResponse() {
        SizeRequest request = new SizeRequest("M");
        Size size = new Size();
        size.setSizeName("M");

        Size savedSize = new Size();
        savedSize.setSizeId(1L);
        savedSize.setSizeName("M");

        SizeResponse expected = new SizeResponse(1L, "M", null, null);

        when(sizeRepository.existsBySizeNameIgnoreCase("M")).thenReturn(false);
        when(sizeMapper.toEntity(request)).thenReturn(size);
        when(sizeRepository.save(size)).thenReturn(savedSize);
        when(sizeMapper.toResponse(savedSize)).thenReturn(expected);

        SizeResponse actual = sizeService.createSize(request);

        assertEquals(expected, actual);
    }

    @Test
    void getSizeByIdShouldThrowNotFoundWhenSizeDoesNotExist() {
        when(sizeRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> sizeService.getSizeById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void getAllSizesShouldReturnMappedResponses() {
        Size first = new Size();
        first.setSizeId(1L);
        first.setSizeName("S");

        Size second = new Size();
        second.setSizeId(2L);
        second.setSizeName("M");

        when(sizeRepository.findAll()).thenReturn(List.of(first, second));
        when(sizeMapper.toResponse(first)).thenReturn(new SizeResponse(1L, "S", null, null));
        when(sizeMapper.toResponse(second)).thenReturn(new SizeResponse(2L, "M", null, null));

        List<SizeResponse> actual = sizeService.getAllSizes();

        assertEquals(2, actual.size());
    }

    @Test
    void updateSizeShouldThrowConflictWhenNewNameAlreadyExists() {
        Size existing = new Size();
        existing.setSizeId(1L);
        existing.setSizeName("S");

        SizeRequest request = new SizeRequest("M");

        when(sizeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(sizeRepository.existsBySizeNameIgnoreCase("M")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> sizeService.updateSize(1L, request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void deleteSizeShouldThrowNotFoundWhenSizeDoesNotExist() {
        when(sizeRepository.existsById(123L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> sizeService.deleteSize(123L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}