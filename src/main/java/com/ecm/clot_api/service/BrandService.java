package com.ecm.clot_api.service;

import com.ecm.clot_api.dto.brand.BrandRequest;
import com.ecm.clot_api.dto.brand.BrandResponse;

import java.util.List;

public interface BrandService {

    BrandResponse createBrand(BrandRequest brandRequest);

    BrandResponse getBrandById(Long brandId);

    List<BrandResponse> getAllBrands();

    BrandResponse updateBrand(Long brandId, BrandRequest brandRequest);

    void deleteBrand(Long brandId);
}
