package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.dto.address.AddressRequest;
import com.ecm.clot_api.dto.address.AddressResponse;
import com.ecm.clot_api.entity.Address;
import com.ecm.clot_api.entity.User;
import com.ecm.clot_api.mapper.AddressMapper;
import com.ecm.clot_api.repository.AddressRepository;
import com.ecm.clot_api.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AddressServiceImplTest {

    @Mock
    private AddressRepository addressRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AddressMapper addressMapper;

    @InjectMocks
    private AddressServiceImpl addressService;

    @Test
    void createAddressShouldThrowNotFoundWhenUserNotExists() {
        AddressRequest request = new AddressRequest("123 Main St", "Apt 1", "City", "State", "12345", "Country", true);
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> addressService.createAddress(1L, request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void getAddressesShouldReturnList() {
        when(addressRepository.findByUserUserIdOrderByDefaultAddressDescAddressIdDesc(1L)).thenReturn(List.of());

        List<AddressResponse> result = addressService.getAddresses(1L);

        assertEquals(0, result.size());
    }

    @Test
    void getAddressShouldThrowNotFoundWhenAddressNotExists() {
        when(addressRepository.findByAddressIdAndUserUserId(1L, 1L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> addressService.getAddress(1L, 1L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void deleteAddressShouldThrowNotFoundWhenAddressNotExists() {
        when(addressRepository.findByAddressIdAndUserUserId(1L, 1L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> addressService.deleteAddress(1L, 1L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void getDefaultAddressShouldThrowNotFoundWhenNotExists() {
        when(addressRepository.findByUserUserIdAndDefaultAddressTrue(1L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> addressService.getDefaultAddress(1L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}