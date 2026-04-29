package com.foodapp.backend.repository;


import com.foodapp.backend.entity.OrderItem;
import com.foodapp.backend.entity.OrderStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("""
    SELECT oi.menuItem.id, SUM(oi.quantity)
    FROM OrderItem oi
    GROUP BY oi.menuItem.id
    ORDER BY SUM(oi.quantity) DESC
""")
    List<Object[]> findTopSellingItems(Pageable pageable);

    boolean existsByOrderUserIdAndMenuItemIdAndOrderStatus(
            UUID userId,
            Long menuItemId,
            OrderStatus status
    );
}