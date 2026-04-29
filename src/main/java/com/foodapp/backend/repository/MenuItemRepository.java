package com.foodapp.backend.repository;

import com.foodapp.backend.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MenuItemRepository
        extends JpaRepository<MenuItem, Long> {

    List<MenuItem> findByCategoryId(Long categoryId);

    List<MenuItem> findTop10ByOrderByCreatedAtDesc();

    boolean existsByCategoryId(Long categoryId);

    long countByCategoryId(Long categoryId);

    Optional<MenuItem> findByNameIgnoreCase(String name);
}
