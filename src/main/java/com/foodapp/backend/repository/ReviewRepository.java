package com.foodapp.backend.repository;


import com.foodapp.backend.entity.Order;
import com.foodapp.backend.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface ReviewRepository extends JpaRepository<Review, Long> {

    // ✅ For product page
    List<Review> findByMenuItemId(Long menuItemId);


    List<Review> findByOrder(Order order);

    int countByMenuItemId(Long menuItemId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.menuItem.id = :menuItemId")
    Double getAverageRating(Long menuItemId);

    // boolean existsByUserIdAndMenuItemId(UUID userId, Long menuItemId);

    boolean existsByUserIdAndMenuItemIdAndOrderId(UUID userId, Long menuItemId, Long orderId);
}