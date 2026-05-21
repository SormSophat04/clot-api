package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.dto.brand.BrandRequest;
import com.ecm.clot_api.dto.brand.BrandResponse;
import com.ecm.clot_api.entity.Brand;
import com.ecm.clot_api.mapper.BrandMapper;
import com.ecm.clot_api.repository.BrandRepository;
import com.ecm.clot_api.service.BrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;
    private final BrandMapper brandMapper;

    @Override
    public BrandResponse createBrand(BrandRequest brandRequest) {
        if (brandRepository.existsByBrandNameIgnoreCase(brandRequest.brandName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Brand already exists");
        }

        Brand brand = brandMapper.toEntity(brandRequest);
        Brand savedBrand = brandRepository.save(brand);
        return brandMapper.toResponse(savedBrand);
    }

    @Override
    public BrandResponse getBrandById(Long brandId) {
        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found"));
        return brandMapper.toResponse(brand);
    }

    @Override
    public List<BrandResponse> getAllBrands() {
        return brandRepository.findAll().stream()
                .map(brandMapper::toResponse).toList();
    }

    @Override
    public BrandResponse updateBrand(Long brandId, BrandRequest brandRequest) {
        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found"));

        if (!brand.getBrandName().equalsIgnoreCase(brandRequest.brandName()) &&
            brandRepository.existsByBrandNameIgnoreCase(brandRequest.brandName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Brand name already exists");
        }

        brandMapper.updateEntityFromRequest(brandRequest, brand);
        Brand updatedBrand = brandRepository.save(brand);
        return brandMapper.toResponse(updatedBrand);
    }

    @Override
    public void deleteBrand(Long brandId) {
        if (!brandRepository.existsById(brandId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found");
        }
        brandRepository.deleteById(brandId);
    }
}
