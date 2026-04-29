package com.foodapp.backend.dtos;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BranchMenuResponse {

    private Long id;
    private Long restaurantId;
    private Long menuItemId;

    private String menuItemName;
    private String imageUrl;

    private BigDecimal price;
    private Integer stockQuantity;
    private boolean isAvailable;
    private Integer preparationTimeMinutes;

    private boolean isVeg;
    private Long categoryId;
}