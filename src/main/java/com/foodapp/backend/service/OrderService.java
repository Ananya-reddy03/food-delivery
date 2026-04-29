package com.foodapp.backend.service;

import com.foodapp.backend.dtos.OrderResponse;
import com.foodapp.backend.entity.OrderStatus;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.UUID;

public interface OrderService {

    // ================= CUSTOMER =================

    OrderResponse placeOrderCOD(
            UUID userId,
            Long addressId,
            String couponCode
    );

    OrderResponse placeOrderAfterPayment(
            UUID userId,
            Long addressId,
            String couponCode
    );

    Page<OrderResponse> getUserOrders(
            UUID userId,
            int page,
            int size
    );

    OrderResponse getOrderById(
            UUID userId,
            Long orderId
    );

    OrderResponse cancelOrder(
            UUID userId,
            Long orderId
    );

    // ================= ADMIN =================

    OrderResponse updateOrderStatus(
            Long orderId,
            OrderStatus status
    );

    List<OrderResponse> getRestaurantOrders(
            Long restaurantId
    );

    // ================= RIDER =================

    OrderResponse pickupOrder(
            UUID riderUserId,
            Long orderId
    );

    OrderResponse deliverOrder(
            UUID riderUserId,
            Long orderId
    );

    List<OrderResponse> getRiderOrders(
            UUID riderUserId
    );

    OrderResponse autoAssignNearestRider(Long orderId);
}