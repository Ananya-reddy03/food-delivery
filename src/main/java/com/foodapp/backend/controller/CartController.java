package com.foodapp.backend.controller;

import com.foodapp.backend.dtos.CartResponse;
import com.foodapp.backend.security.CustomUserPrincipal;
import com.foodapp.backend.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@PreAuthorize("hasRole('CUSTOMER')")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public CartResponse getCart(
            @AuthenticationPrincipal
            CustomUserPrincipal user
    ) {
        return cartService.getCart(
                user.getUserId()
        );
    }

    @PostMapping("/add")
    public CartResponse addToCart(
            @AuthenticationPrincipal
            CustomUserPrincipal user,

            @RequestParam Long restaurantId,
            @RequestParam Long menuItemId
    ) {
        return cartService.addToCart(
                user.getUserId(),
                restaurantId,
                menuItemId
        );
    }

    @PatchMapping("/update")
    public CartResponse updateQuantity(
            @AuthenticationPrincipal
            CustomUserPrincipal user,

            @RequestParam Long restaurantId,
            @RequestParam Long menuItemId,
            @RequestParam int delta
    ) {
        return cartService.updateQuantity(
                user.getUserId(),
                restaurantId,
                menuItemId,
                delta
        );
    }

    @DeleteMapping("/item")
    public CartResponse removeItem(
            @AuthenticationPrincipal
            CustomUserPrincipal user,

            @RequestParam Long restaurantId,
            @RequestParam Long menuItemId
    ) {
        return cartService.removeItem(
                user.getUserId(),
                restaurantId,
                menuItemId
        );
    }

    @DeleteMapping("/clear")
    public String clearCart(
            @AuthenticationPrincipal
            CustomUserPrincipal user
    ) {
        cartService.clearCart(
                user.getUserId()
        );

        return "Cart cleared successfully";
    }
}