package com.foodapp.backend.service;

import com.foodapp.backend.dtos.AddressRequest;
import com.foodapp.backend.dtos.AddressResponse;

import java.util.List;
import java.util.UUID;

public interface AddressService {

    AddressResponse addAddress(AddressRequest request, UUID userId);

    List<AddressResponse> getAllAddresses(UUID userId);

    AddressResponse updateAddress(Long addressId, AddressRequest request, UUID userId);

    void deleteAddress(Long addressId, UUID userId);

    AddressResponse setDefaultAddress(Long addressId, UUID userId);
}
