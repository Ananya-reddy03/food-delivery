package com.foodapp.backend.dtos;


import lombok.*;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CartItemResponse {

    private Long menuItemId;

    private String name;

    private String imageUrl;

    private Long restaurantId;

    private String restaurantName;

    private Boolean isVeg;

    private BigDecimal price;      // priceAtTime

    private Integer quantity;

    private BigDecimal subtotal;
}
