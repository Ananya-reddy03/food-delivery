package com.foodapp.backend.dtos;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ProfileResponse {

    private UserProfile user;
    private List<AddressResponse> addresses;
    private List<ProfileOrderResponse> recentOrders;
    private Integer wishlistCount;
    private List<WishlistItemResponse> wishlistPreview;
}
