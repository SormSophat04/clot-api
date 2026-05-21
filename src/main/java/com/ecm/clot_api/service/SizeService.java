package com.ecm.clot_api.service;

import com.ecm.clot_api.dto.size.SizeRequest;
import com.ecm.clot_api.dto.size.SizeResponse;

import java.util.List;

public interface SizeService {

    SizeResponse createSize(SizeRequest sizeRequest);

    SizeResponse getSizeById(Long sizeId);

    List<SizeResponse> getAllSizes();

    SizeResponse updateSize(Long sizeId, SizeRequest sizeRequest);

    void deleteSize(Long sizeId);
}
