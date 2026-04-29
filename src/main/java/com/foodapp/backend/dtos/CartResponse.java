package com.foodapp.backend.dtos;


import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CartResponse {

    private Long cartId;

    private UUID userId;

    private Integer totalItems;

    private BigDecimal totalAmount;

    private List<CartItemResponse> items;
}
