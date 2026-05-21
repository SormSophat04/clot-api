package com.ecm.clot_api.service;

import com.ecm.clot_api.dto.address.AddressRequest;
import com.ecm.clot_api.dto.address.AddressResponse;

import java.util.List;

public interface AddressService {

    AddressResponse createAddress(Long userId, AddressRequest addressRequest);

    List<AddressResponse> getAddresses(Long userId);

    AddressResponse getAddress(Long userId, Long addressId);

    AddressResponse updateAddress(Long userId, Long addressId, AddressRequest addressRequest);

    AddressResponse setDefaultAddress(Long userId, Long addressId);

    AddressResponse getDefaultAddress(Long userId);

    void deleteAddress(Long userId, Long addressId);
}
