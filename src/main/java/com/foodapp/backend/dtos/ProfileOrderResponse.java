package com.foodapp.backend.dtos;

import com.foodapp.backend.entity.OrderStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileOrderResponse {

    private Long orderId;
    private String orderNumber;
    private BigDecimal finalAmount;
    private OrderStatus status;
    private LocalDateTime placedAt;
}