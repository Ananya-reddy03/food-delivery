package com.foodapp.backend.repository;

import com.foodapp.backend.entity.BranchMenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BranchMenuItemRepository
        extends JpaRepository<BranchMenuItem, Long> {

    List<BranchMenuItem> findByRestaurantId(Long restaurantId);

    List<BranchMenuItem> findByRestaurantIdAndIsAvailableTrue(Long restaurantId);

    Optional<BranchMenuItem> findByRestaurantIdAndMenuItemId(
            Long restaurantId,
            Long menuItemId
    );

    boolean existsByRestaurantIdAndMenuItemId(
            Long restaurantId,
            Long menuItemId
    );
}