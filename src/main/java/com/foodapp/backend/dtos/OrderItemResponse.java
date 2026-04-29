package com.foodapp.backend.dtos;


import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class OrderItemResponse {

    private Long menuItemId;

    private String name;        // item name for UI
    private String imageUrl;    // for frontend display
    private Boolean isVeg;

    private BigDecimal price;   // price at time
    private Integer quantity;
    private BigDecimal subtotal;
}