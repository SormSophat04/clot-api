package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.dto.address.AddressRequest;
import com.ecm.clot_api.dto.address.AddressResponse;
import com.ecm.clot_api.entity.Address;
import com.ecm.clot_api.entity.User;
import com.ecm.clot_api.mapper.AddressMapper;
import com.ecm.clot_api.repository.AddressRepository;
import com.ecm.clot_api.repository.UserRepository;
import com.ecm.clot_api.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final AddressMapper addressMapper;

    @Override
    @Transactional
    public AddressResponse createAddress(Long userId, AddressRequest addressRequest) {
        User user = findUserOrThrow(userId);
        Address address = addressMapper.toEntity(addressRequest);
        address.setUser(user);

        boolean shouldBeDefault = Boolean.TRUE.equals(addressRequest.isDefault())
                || !addressRepository.existsByUserUserIdAndDefaultAddressTrue(userId);

        if (shouldBeDefault) {
            addressRepository.clearDefaultForUser(userId);
            address.setDefaultAddress(true);
        } else {
            address.setDefaultAddress(false);
        }

        Address savedAddress = addressRepository.save(address);
        return addressMapper.toResponse(savedAddress);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getAddresses(Long userId) {
        return addressRepository.findByUserUserIdOrderByDefaultAddressDescAddressIdDesc(userId).stream()
                .map(addressMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getAddress(Long userId, Long addressId) {
        Address address = findAddressOrThrow(userId, addressId);
        return addressMapper.toResponse(address);
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(Long userId, Long addressId, AddressRequest addressRequest) {
        Address address = findAddressOrThrow(userId, addressId);
        boolean wasDefault = Boolean.TRUE.equals(address.getDefaultAddress());

        addressMapper.updateEntityFromRequest(addressRequest, address);

        if (addressRequest.isDefault() != null) {
            if (Boolean.TRUE.equals(addressRequest.isDefault())) {
                addressRepository.clearDefaultForUser(userId);
                address.setDefaultAddress(true);
            } else {
                if (wasDefault && !hasAnotherDefaultAddress(userId, addressId)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one default address is required");
                }
                address.setDefaultAddress(false);
            }
        }

        Address updatedAddress = addressRepository.save(address);
        return addressMapper.toResponse(updatedAddress);
    }

    @Override
    @Transactional
    public AddressResponse setDefaultAddress(Long userId, Long addressId) {
        Address address = findAddressOrThrow(userId, addressId);
        addressRepository.clearDefaultForUser(userId);
        address.setDefaultAddress(true);
        Address updatedAddress = addressRepository.save(address);
        return addressMapper.toResponse(updatedAddress);
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse getDefaultAddress(Long userId) {
        Address address = addressRepository.findByUserUserIdAndDefaultAddressTrue(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Default address not found"));
        return addressMapper.toResponse(address);
    }

    @Override
    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = findAddressOrThrow(userId, addressId);
        boolean wasDefault = Boolean.TRUE.equals(address.getDefaultAddress());
        addressRepository.delete(address);

        if (wasDefault) {
            addressRepository.findFirstByUserUserIdOrderByAddressIdAsc(userId).ifPresent(nextAddress -> {
                nextAddress.setDefaultAddress(true);
                addressRepository.save(nextAddress);
            });
        }
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private Address findAddressOrThrow(Long userId, Long addressId) {
        return addressRepository.findByAddressIdAndUserUserId(addressId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Address not found"));
    }

    private boolean hasAnotherDefaultAddress(Long userId, Long currentAddressId) {
        return addressRepository.findByUserUserIdAndDefaultAddressTrue(userId)
                .filter(address -> !address.getAddressId().equals(currentAddressId))
                .isPresent();
    }
}
