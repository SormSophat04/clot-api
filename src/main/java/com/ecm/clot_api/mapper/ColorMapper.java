package com.ecm.clot_api.mapper;

import com.ecm.clot_api.dto.color.ColorRequest;
import com.ecm.clot_api.dto.color.ColorResponse;
import com.ecm.clot_api.entity.Color;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ColorMapper {

    Color toEntity(ColorRequest request);

    @Mapping(target = "createdAt", source = "entity.createAt")
    @Mapping(target = "updatedAt", source = "entity.updateAt")
    ColorResponse toResponse(Color entity);

    void updateEntityFromRequest(ColorRequest request, @MappingTarget Color entity);
}
