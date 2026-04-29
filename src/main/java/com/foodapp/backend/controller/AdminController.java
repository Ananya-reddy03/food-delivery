package com.foodapp.backend.controller;


import com.foodapp.backend.dtos.CreateRiderRequest;
import com.foodapp.backend.security.CustomUserPrincipal;
import com.foodapp.backend.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService service;

    @PostMapping("/rider")
    public String createRider(
            @AuthenticationPrincipal
            CustomUserPrincipal principal,

            @RequestBody CreateRiderRequest request
    ) {
        return service.createRider(
                principal.getUserId(),
                request
        );
    }
}