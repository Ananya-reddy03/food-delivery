package com.foodapp.backend.controller;

import com.foodapp.backend.dtos.ProfileResponse;
import com.foodapp.backend.security.CustomUserPrincipal;
import com.foodapp.backend.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("hasRole('CUSTOMER')")
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public ProfileResponse getProfile(
            @AuthenticationPrincipal CustomUserPrincipal user
    ) {
        return profileService.getProfile(user.getUserId());
    }
}
