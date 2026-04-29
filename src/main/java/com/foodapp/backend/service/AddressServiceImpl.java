package com.foodapp.backend.service;

import com.foodapp.backend.dtos.AddressRequest;
import com.foodapp.backend.dtos.AddressResponse;
import com.foodapp.backend.entity.Address;
import com.foodapp.backend.entity.User;
import com.foodapp.backend.exception.BadRequestException;
import com.foodapp.backend.exception.ResourceNotFoundException;
import com.foodapp.backend.exception.UnauthorizedException;
import com.foodapp.backend.repository.AddressRepository;
import com.foodapp.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    @Override
    public AddressResponse addAddress(AddressRequest request, UUID userId) {

        User user = getUser(userId);

        //  HANDLE DEFAULT
        if (request.isDefault()) {
            unsetExistingDefault(user);
        }

        Address address = Address.builder()
                .fullName(request.getFullName())
                .phoneNumber(request.getPhoneNumber())
                .street(request.getStreet())
                .city(request.getCity())
                .state(request.getState())
                .pinCode(request.getPinCode())
                .country(request.getCountry())
                .type(request.getType())
                .isDefault(request.isDefault())
                .user(user)
                .build();

        return map(addressRepository.save(address));
    }

    @Override
    public List<AddressResponse> getAllAddresses(UUID userId) {

        User user = getUser(userId);

        return addressRepository.findByUserAndIsDeletedFalse(user)
                .stream()
                .map(this::map)
                .toList();
    }

    @Override
    public AddressResponse updateAddress(Long addressId, AddressRequest request, UUID userId) {

        User user = getUser(userId);

        Address address = addressRepository.findByIdAndUser(addressId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        if (address.getIsDeleted()) {
            throw new BadRequestException("Address is deleted");
        }

        //HANDLE DEFAULT SWITCH
        if (request.isDefault()) {
            unsetExistingDefault(user);
        }

        address.setFullName(request.getFullName());
        address.setPhoneNumber(request.getPhoneNumber());
        address.setStreet(request.getStreet());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPinCode(request.getPinCode());
        address.setCountry(request.getCountry());
        address.setType(request.getType());
        address.setDefault(request.isDefault());

        return map(addressRepository.save(address));
    }

    @Override
    public void deleteAddress(Long addressId, UUID userId) {

        User user = getUser(userId);

        Address address = addressRepository.findByIdAndUser(addressId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        address.setIsDeleted(true);

        //  IF DEFAULT ADDRESS DELETED → REMOVE DEFAULT
        if (address.isDefault()) {
            address.setDefault(false);
        }

        addressRepository.save(address);
    }

    @Override
    public AddressResponse setDefaultAddress(Long addressId, UUID userId) {

        User user = getUser(userId);

        Address address = addressRepository.findByIdAndUser(addressId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        if (address.getIsDeleted()) {
            throw new BadRequestException("Cannot set deleted address");
        }

        unsetExistingDefault(user);

        address.setDefault(true);

        return map(addressRepository.save(address));
    }

    // ---------------- HELPERS ----------------

    private void unsetExistingDefault(User user) {
        addressRepository.findByUserAndIsDefaultTrue(user)
                .ifPresent(a -> {
                    a.setDefault(false);
                    addressRepository.save(a);
                });
    }

    private User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
    }

    private AddressResponse map(Address a) {
        return AddressResponse.builder()
                .id(a.getId())
                .fullName(a.getFullName())
                .phoneNumber(a.getPhoneNumber())
                .street(a.getStreet())
                .city(a.getCity())
                .state(a.getState())
                .pinCode(a.getPinCode())
                .country(a.getCountry())
                .type(a.getType())
                .isDefault(a.isDefault())
                .build();
    }
}
