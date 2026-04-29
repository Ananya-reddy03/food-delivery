package com.foodapp.backend.dtos;


import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuItemResponse {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private boolean isAvailable;
    private Integer stockQuantity;
    private boolean isVeg;
    private Long categoryId;

    private Double averageRating;
    private Integer totalReviews;
}
