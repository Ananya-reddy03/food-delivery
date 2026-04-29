package com.foodapp.backend.dtos;

import com.foodapp.backend.entity.OrderStatus;
import com.foodapp.backend.entity.PaymentMethod;
import com.foodapp.backend.entity.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderResponse {

    private Long orderId;
    private String orderNumber;

    private OrderStatus status;

    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;

    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal deliveryFee;
    private BigDecimal finalAmount;

    private LocalDateTime placedAt;

    private DeliveryAddressResponse deliveryAddress;

    private List<OrderItemResponse> items;
    private List<ReviewResponse> reviews;
}
