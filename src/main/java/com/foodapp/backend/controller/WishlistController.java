package com.foodapp.backend.controller;

import com.foodapp.backend.dtos.WishlistResponse;
import com.foodapp.backend.security.CustomUserPrincipal;
import com.foodapp.backend.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wishlist")
@PreAuthorize("hasRole('CUSTOMER')")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    // ✅ GET WISHLIST
    @GetMapping
    public WishlistResponse getWishlist(
            @AuthenticationPrincipal CustomUserPrincipal user
    ) {
        return wishlistService.getWishlist(user.getUserId());
    }

    // ✅ ADD ITEM
    @PostMapping("/add/{menuItemId}")
    public String addToWishlist(
            @AuthenticationPrincipal CustomUserPrincipal user,
            @PathVariable Long menuItemId
    ) {
        wishlistService.addToWishlist(user.getUserId(), menuItemId);
        return "Item added to wishlist";
    }

    // ✅ REMOVE ITEM
    @DeleteMapping("/remove/{menuItemId}")
    public String removeFromWishlist(
            @AuthenticationPrincipal CustomUserPrincipal user,
            @PathVariable Long menuItemId
    ) {
        wishlistService.removeFromWishlist(user.getUserId(), menuItemId);
        return "Item removed from wishlist";
    }

    // ✅ CLEAR ALL
    @DeleteMapping("/clear")
    public String clearWishlist(
            @AuthenticationPrincipal CustomUserPrincipal user
    ) {
        wishlistService.clearWishlist(user.getUserId());
        return "Wishlist cleared";
    }
}
