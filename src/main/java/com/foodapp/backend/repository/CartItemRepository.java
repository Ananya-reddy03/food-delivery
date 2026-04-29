package com.foodapp.backend.repository;

import com.foodapp.backend.entity.Cart;
import com.foodapp.backend.entity.CartItem;
import com.foodapp.backend.entity.MenuItem;
import com.foodapp.backend.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository
        extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCartAndMenuItemAndRestaurant(
            Cart cart,
            MenuItem menuItem,
            Restaurant restaurant
    );

    List<CartItem> findByCart(Cart cart);

    void deleteByCart(Cart cart);

    boolean existsByCart(Cart cart);
}