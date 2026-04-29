package com.foodapp.backend.controller;

import com.foodapp.backend.dtos.AddressRequest;
import com.foodapp.backend.dtos.AddressResponse;
import com.foodapp.backend.security.CustomUserPrincipal;
import com.foodapp.backend.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@PreAuthorize("hasRole('CUSTOMER')")
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @PostMapping
    public AddressResponse add(
            @AuthenticationPrincipal CustomUserPrincipal user,
            @RequestBody AddressRequest request
    ) {
        return addressService.addAddress(request, user.getUserId());
    }

    @GetMapping
    public List<AddressResponse> getAll(
            @AuthenticationPrincipal CustomUserPrincipal user
    ) {
        return addressService.getAllAddresses(user.getUserId());
    }

    @PutMapping("/{id}")
    public AddressResponse update(
            @PathVariable Long id,
            @RequestBody AddressRequest request,
            @AuthenticationPrincipal CustomUserPrincipal user
    ) {
        return addressService.updateAddress(id, request, user.getUserId());
    }

    @DeleteMapping("/{id}")
    public String delete(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserPrincipal user
    ) {
        addressService.deleteAddress(id, user.getUserId());
        return "Address deleted";
    }

    @PatchMapping("/{id}/default")
    public AddressResponse setDefault(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserPrincipal user
    ) {
        return addressService.setDefaultAddress(id, user.getUserId());
    }
}
