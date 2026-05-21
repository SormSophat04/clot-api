package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.dto.size.SizeRequest;
import com.ecm.clot_api.dto.size.SizeResponse;
import com.ecm.clot_api.entity.Size;
import com.ecm.clot_api.mapper.SizeMapper;
import com.ecm.clot_api.repository.SizeRepository;
import com.ecm.clot_api.service.SizeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SizeServiceImpl implements SizeService {

    private final SizeRepository sizeRepository;
    private final SizeMapper sizeMapper;

    @Override
    public SizeResponse createSize(SizeRequest sizeRequest) {
        if (sizeRepository.existsBySizeNameIgnoreCase(sizeRequest.sizeName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Size already exists");
        }

        Size size = sizeMapper.toEntity(sizeRequest);
        Size savedSize = sizeRepository.save(size);
        return sizeMapper.toResponse(savedSize);
    }

    @Override
    public SizeResponse getSizeById(Long sizeId) {
        Size size = sizeRepository.findById(sizeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Size not found"));
        return sizeMapper.toResponse(size);
    }

    @Override
    public List<SizeResponse> getAllSizes() {
        return sizeRepository.findAll().stream()
                .map(sizeMapper::toResponse).toList();
    }

    @Override
    public SizeResponse updateSize(Long sizeId, SizeRequest sizeRequest) {
        Size size = sizeRepository.findById(sizeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Size not found"));

        if (!size.getSizeName().equalsIgnoreCase(sizeRequest.sizeName()) &&
            sizeRepository.existsBySizeNameIgnoreCase(sizeRequest.sizeName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Size name already exists");
        }

        sizeMapper.updateEntityFromRequest(sizeRequest, size);
        Size updatedSize = sizeRepository.save(size);
        return sizeMapper.toResponse(updatedSize);
    }

    @Override
    public void deleteSize(Long sizeId) {
        if (!sizeRepository.existsById(sizeId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Size not found");
        }
        sizeRepository.deleteById(sizeId);
    }
}
