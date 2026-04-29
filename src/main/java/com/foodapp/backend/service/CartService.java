package com.foodapp.backend.service;

import com.foodapp.backend.dtos.CartResponse;

import java.util.UUID;

public interface CartService {

    CartResponse getCart(UUID userId);

    CartResponse addToCart(
            UUID userId,
            Long restaurantId,
            Long menuItemId
    );

    CartResponse updateQuantity(
            UUID userId,
            Long restaurantId,
            Long menuItemId,
            int delta
    );

    CartResponse removeItem(
            UUID userId,
            Long restaurantId,
            Long menuItemId
    );

    void clearCart(UUID userId);
}