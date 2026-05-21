package com.ecm.clot_api.mapper;

import com.ecm.clot_api.dto.address.AddressRequest;
import com.ecm.clot_api.dto.address.AddressResponse;
import com.ecm.clot_api.entity.Address;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.stream.Collectors;
import java.util.stream.Stream;

@Mapper(componentModel = "spring")
public interface AddressMapper {

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "defaultAddress", expression = "java(Boolean.TRUE.equals(request.isDefault()))")
    Address toEntity(AddressRequest request);

    @Mapping(target = "userId", source = "address.user.userId")
    @Mapping(target = "isDefault", source = "address.defaultAddress")
    @Mapping(target = "fullAddress", expression = "java(formatFullAddress(address))")
    @Mapping(target = "createdAt", source = "address.createAt")
    @Mapping(target = "updatedAt", source = "address.updateAt")
    AddressResponse toResponse(Address address);

    @Mapping(target = "addressId", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "defaultAddress", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void updateEntityFromRequest(AddressRequest request, @MappingTarget Address address);

    default String formatFullAddress(Address address) {
        if (address == null) {
            return null;
        }

        return Stream.of(
                        address.getStreetAddress(),
                        address.getAddressLine2(),
                        address.getCity(),
                        address.getState(),
                        address.getPostalCode(),
                        address.getCountry())
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim)
                .collect(Collectors.joining(", "));
    }
}
