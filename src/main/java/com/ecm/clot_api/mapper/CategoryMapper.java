package com.ecm.clot_api.mapper;

import com.ecm.clot_api.dto.category.CategoryRequest;
import com.ecm.clot_api.dto.category.CategoryResponse;
import com.ecm.clot_api.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    Category toEntity(CategoryRequest request);

    @Mapping(target = "createdAt", source = "entity.createAt")
    @Mapping(target = "updatedAt", source = "entity.updateAt")
    CategoryResponse toResponse(Category entity);

    void updateEntityFromRequest(CategoryRequest request, @MappingTarget Category entity);
}
