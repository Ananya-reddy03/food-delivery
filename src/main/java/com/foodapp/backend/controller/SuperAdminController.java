package com.foodapp.backend.controller;

import com.foodapp.backend.dtos.CreateAdminRequest;
import com.foodapp.backend.dtos.CreateRestaurantRequest;
import com.foodapp.backend.service.SuperAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/superadmin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class SuperAdminController {

    private final SuperAdminService service;

    @PostMapping("/restaurant")
    public String createRestaurant(
            @RequestBody CreateRestaurantRequest request
    ) {
        return service.createRestaurant(request);
    }

    @PostMapping("/admin")
    public String createAdmin(
            @RequestBody CreateAdminRequest request
    ) {
        return service.createAdmin(request);
    }
}