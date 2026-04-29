package com.foodapp.backend.controller;


import com.foodapp.backend.dtos.BranchMenuRequest;
import com.foodapp.backend.dtos.BranchMenuResponse;
import com.foodapp.backend.security.CustomUserPrincipal;
import com.foodapp.backend.service.BranchMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/branch-menu")
public class BranchMenuController {

    private final BranchMenuService service;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public BranchMenuResponse add(
            @AuthenticationPrincipal
            CustomUserPrincipal user,

            @RequestBody
            BranchMenuRequest request
    ) {
        return service.addToBranch(
                user.getUserId(),
                request
        );
    }

    @PatchMapping("/{id}/price")
    @PreAuthorize("hasRole('ADMIN')")
    public BranchMenuResponse updatePrice(
            @AuthenticationPrincipal
            CustomUserPrincipal user,

            @PathVariable Long id,
            @RequestParam BigDecimal price
    ) {
        return service.updatePrice(
                user.getUserId(),
                id,
                price
        );
    }

    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public BranchMenuResponse updateStock(
            @AuthenticationPrincipal
            CustomUserPrincipal user,

            @PathVariable Long id,
            @RequestParam Integer stock
    ) {
        return service.updateStock(
                user.getUserId(),
                id,
                stock
        );
    }

    @PatchMapping("/{id}/availability")
    @PreAuthorize("hasRole('ADMIN')")
    public BranchMenuResponse updateAvailability(
            @AuthenticationPrincipal
            CustomUserPrincipal user,

            @PathVariable Long id,
            @RequestParam boolean available
    ) {
        return service.updateAvailability(
                user.getUserId(),
                id,
                available
        );
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('ADMIN')")
    public List<BranchMenuResponse> myMenu(
            @AuthenticationPrincipal
            CustomUserPrincipal user
    ) {
        return service.getMyBranchMenu(
                user.getUserId()
        );
    }

    @GetMapping("/restaurant/{restaurantId}")
    public List<BranchMenuResponse> publicMenu(
            @PathVariable Long restaurantId
    ) {
        return service.getPublicBranchMenu(
                restaurantId
        );
    }
}
