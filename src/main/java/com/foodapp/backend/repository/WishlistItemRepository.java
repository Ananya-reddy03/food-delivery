package com.foodapp.backend.repository;

import com.foodapp.backend.entity.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {

    boolean existsByWishlistIdAndMenuItemId(Long wishlistId, Long menuItemId);

    Optional<WishlistItem> findByWishlistIdAndMenuItemId(Long wishlistId, Long menuItemId);

    List<WishlistItem> findByWishlistId(Long wishlistId);

    long countByWishlistId(Long wishlistId);

    void deleteByWishlistId(Long wishlistId);
}