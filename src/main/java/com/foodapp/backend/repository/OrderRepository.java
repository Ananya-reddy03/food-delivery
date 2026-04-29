package com.foodapp.backend.repository;

import com.foodapp.backend.entity.DeliveryPartner;
import com.foodapp.backend.entity.Order;
import com.foodapp.backend.entity.OrderStatus;
import com.foodapp.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // ================= CUSTOMER =================

    Page<Order> findByUserOrderByCreatedAtDesc(
            User user,
            Pageable pageable
    );

    List<Order> findTop5ByUserIdOrderByCreatedAtDesc(
            UUID userId
    );

    // ================= RIDER =================

    Optional<Order> findByRider(
            DeliveryPartner rider
    );

    Optional<Order> findByRiderAndStatus(
            DeliveryPartner rider,
            OrderStatus status
    );

    List<Order> findByRiderIdOrderByCreatedAtDesc(
            Long riderId
    );

    // ================= RESTAURANT =================

    List<Order> findByRestaurantIdOrderByCreatedAtDesc(
            Long restaurantId
    );

    List<Order> findByRestaurantIdAndStatusOrderByCreatedAtDesc(
            Long restaurantId,
            OrderStatus status
    );

    long countByRestaurantIdAndStatus(
            Long restaurantId,
            OrderStatus status
    );
}