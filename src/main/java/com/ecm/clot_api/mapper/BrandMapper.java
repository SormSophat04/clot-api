package com.ecm.clot_api.mapper;

import com.ecm.clot_api.dto.brand.BrandRequest;
import com.ecm.clot_api.dto.brand.BrandResponse;
import com.ecm.clot_api.entity.Brand;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface BrandMapper {

    Brand toEntity(BrandRequest request);

    @Mapping(target = "createdAt", source = "entity.createAt")
    @Mapping(target = "updatedAt", source = "entity.updateAt")
    BrandResponse toResponse(Brand entity);

    void updateEntityFromRequest(BrandRequest request, @MappingTarget Brand entity);
}
