package com.foodapp.backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WishlistItemResponse {

    private Long id;
    private Long menuItemId;
    private String name;
    private String imageUrl;
    private BigDecimal price;
    private Boolean isVeg;
    private LocalDateTime addedAt;
}
