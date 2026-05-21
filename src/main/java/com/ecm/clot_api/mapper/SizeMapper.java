package com.ecm.clot_api.mapper;

import com.ecm.clot_api.dto.size.SizeRequest;
import com.ecm.clot_api.dto.size.SizeResponse;
import com.ecm.clot_api.entity.Size;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface SizeMapper {

    Size toEntity(SizeRequest request);

    @Mapping(target = "createdAt", source = "entity.createAt")
    @Mapping(target = "updatedAt", source = "entity.updateAt")
    SizeResponse toResponse(Size entity);

    void updateEntityFromRequest(SizeRequest request, @MappingTarget Size entity);
}
