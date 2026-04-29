package com.foodapp.backend.service;

import com.foodapp.backend.dtos.*;
import com.foodapp.backend.entity.Address;
import com.foodapp.backend.entity.Order;
import com.foodapp.backend.entity.User;
import com.foodapp.backend.entity.Wishlist;
import com.foodapp.backend.repository.AddressRepository;
import com.foodapp.backend.repository.OrderRepository;
import com.foodapp.backend.repository.UserRepository;
import com.foodapp.backend.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final OrderRepository orderRepository;
    private final WishlistRepository wishlistRepository;

    @Override
    public ProfileResponse getProfile(UUID userId) {

        // ✅ USER
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserProfile userDTO = UserProfile.builder()
                .id(user.getId())
                .name(user.getUsername())
                .email(user.getEmail())
                .build();

        // ✅ ADDRESSES
        List<AddressResponse> addresses = addressRepository.findByUserId(userId)
                .stream()
                .map(this::mapToAddressResponse)
                .toList();

        // ✅ RECENT ORDERS
        List<ProfileOrderResponse> recentOrders = orderRepository
                .findTop5ByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToOrderResponse)
                .toList();

        // ✅ WISHLIST (FETCH ONCE - IMPORTANT FIX)
        Wishlist wishlist = wishlistRepository.findByUserId(userId).orElse(null);

        int wishlistCount = wishlist != null ? wishlist.getItemCount() : 0;

        List<WishlistItemResponse> wishlistPreview =
                wishlist != null
                        ? wishlist.getItems().stream()
                        .limit(3)
                        .map(item -> WishlistItemResponse.builder()
                                .menuItemId(item.getMenuItem().getId())
                                .name(item.getMenuItem().getName())
                                .imageUrl(item.getMenuItem().getImageUrl())
                                .build())
                        .toList()
                        : List.<WishlistItemResponse>of();

        // ✅ FINAL RESPONSE
        return ProfileResponse.builder()
                .user(userDTO)
                .addresses(addresses)
                .recentOrders(recentOrders)
                .wishlistCount(wishlistCount)
                .wishlistPreview(wishlistPreview)
                .build();
    }

    // ================= MAPPERS =================

    private AddressResponse mapToAddressResponse(Address address) {
        return AddressResponse.builder()
                .id(address.getId())
                .fullName(address.getFullName())
                .phoneNumber(address.getPhoneNumber())
                .street(address.getStreet())
                .city(address.getCity())
                .state(address.getState())
                .pinCode(address.getPinCode())
                .country(address.getCountry())
                .build();
    }

    private ProfileOrderResponse mapToOrderResponse(Order order) {
        return ProfileOrderResponse.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .finalAmount(order.getFinalAmount())
                .status(order.getStatus())
                .placedAt(order.getPlacedAt())
                .build();
    }
}