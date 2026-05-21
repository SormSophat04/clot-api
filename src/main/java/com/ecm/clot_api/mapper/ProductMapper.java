package com.ecm.clot_api.mapper;

import com.ecm.clot_api.dto.brand.BrandResponse;
import com.ecm.clot_api.dto.category.CategoryResponse;
import com.ecm.clot_api.dto.color.ColorResponse;
import com.ecm.clot_api.dto.product.ProductRequest;
import com.ecm.clot_api.dto.product.ProductResponse;
import com.ecm.clot_api.dto.size.SizeResponse;
import com.ecm.clot_api.entity.Brand;
import com.ecm.clot_api.entity.Category;
import com.ecm.clot_api.entity.Color;
import com.ecm.clot_api.entity.Product;
import com.ecm.clot_api.entity.ProductImages;
import com.ecm.clot_api.entity.Size;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "category", source = "categoryId", qualifiedByName = "mapCategoryId")
    @Mapping(target = "brand", source = "brandId", qualifiedByName = "mapBrandId")
    @Mapping(target = "colors", source = "colorIds", qualifiedByName = "mapColorIds")
    @Mapping(target = "sizes", source = "sizeIds", qualifiedByName = "mapSizeIds")
    Product toEntity(ProductRequest request);

    @Mapping(target = "category", source = "product.category", qualifiedByName = "toCategoryResponse")
    @Mapping(target = "brand", source = "product.brand", qualifiedByName = "toBrandResponse")
    @Mapping(target = "types", source = "product.types", qualifiedByName = "toTypeList")
    @Mapping(target = "colors", source = "product.colors", qualifiedByName = "toColorResponseList")
    @Mapping(target = "sizes", source = "product.sizes", qualifiedByName = "toSizeResponseList")
    // Images are served from dedicated product image endpoints to keep product list payload light and stable.
    @Mapping(target = "images", expression = "java(java.util.List.of())")
    @Mapping(target = "createdAt", source = "product.createAt")
    @Mapping(target = "updatedAt", source = "product.updateAt")
    ProductResponse toResponse(Product product);

    @Named("mapCategoryId")
    default Category mapCategoryId(Long categoryId) {
        if (categoryId == null) return null;
        Category category = new Category();
        category.setCategoryId(categoryId);
        return category;
    }

    @Named("mapBrandId")
    default Brand mapBrandId(Long brandId) {
        if (brandId == null) return null;
        Brand brand = new Brand();
        brand.setBrandId(brandId);
        return brand;
    }

    @Named("mapColorId")
    default Color mapColorId(Long colorId) {
        if (colorId == null) return null;
        Color color = new Color();
        color.setColorId(colorId);
        return color;
    }

    @Named("mapSizeId")
    default Size mapSizeId(Long sizeId) {
        if (sizeId == null) return null;
        Size size = new Size();
        size.setSizeId(sizeId);
        return size;
    }

    @Named("mapColorIds")
    default Set<Color> mapColorIds(List<Long> colorIds) {
        if (colorIds == null || colorIds.isEmpty()) {
            return Set.of();
        }
        return colorIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .map(this::mapColorId)
                .collect(Collectors.toSet());
    }

    @Named("mapSizeIds")
    default Set<Size> mapSizeIds(List<Long> sizeIds) {
        if (sizeIds == null || sizeIds.isEmpty()) {
            return Set.of();
        }
        return sizeIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .map(this::mapSizeId)
                .collect(Collectors.toSet());
    }

    @Named("toCategoryResponse")
    default CategoryResponse toCategoryResponse(Category category) {
        if (category == null) return null;
        return new CategoryResponse(
                category.getCategoryId(),
                category.getCategoryName(),
                category.getImage(),
                category.getCreateAt(),
                category.getUpdateAt()
        );
    }

    @Named("toBrandResponse")
    default BrandResponse toBrandResponse(Brand brand) {
        if (brand == null) return null;
        return new BrandResponse(
                brand.getBrandId(),
                brand.getBrandName(),
                brand.getCreateAt(),
                brand.getUpdateAt()
        );
    }

    @Named("toColorResponse")
    default ColorResponse toColorResponse(Color color) {
        if (color == null) return null;
        return new ColorResponse(
                color.getColorId(),
                color.getColorName(),
                color.getCreateAt(),
                color.getUpdateAt()
        );
    }

    @Named("toSizeResponse")
    default SizeResponse toSizeResponse(Size size) {
        if (size == null) return null;
        return new SizeResponse(
                size.getSizeId(),
                size.getSizeName(),
                size.getCreateAt(),
                size.getUpdateAt()
        );
    }

    @Named("toColorResponseList")
    default List<ColorResponse> mapColors(Set<Color> colors) {
        if (colors == null || colors.isEmpty()) {
            return List.of();
        }
        return colors.stream()
                .map(this::toColorResponse)
                .toList();
    }

    @Named("toTypeList")
    default List<String> mapTypes(Set<String> types) {
        if (types == null || types.isEmpty()) {
            return List.of();
        }
        return types.stream()
                .filter(Objects::nonNull)
                .map(value -> value.trim().toLowerCase(Locale.ROOT))
                .filter(value -> !value.isEmpty())
                .distinct()
                .sorted()
                .toList();
    }

    @Named("toSizeResponseList")
    default List<SizeResponse> mapSizes(Set<Size> sizes) {
        if (sizes == null || sizes.isEmpty()) {
            return List.of();
        }
        return sizes.stream()
                .map(this::toSizeResponse)
                .toList();
    }

    @Named("toImageBase64List")
    default List<String> mapImages(Set<ProductImages> images) {
        if (images == null || images.isEmpty()) {
            return List.of();
        }
        return images.stream()
                .map(ProductImages::getProductImage)
                .filter(image -> image != null && image.length > 0)
                .map(Base64.getEncoder()::encodeToString)
                .toList();
    }
}
