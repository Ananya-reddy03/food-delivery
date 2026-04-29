package com.foodapp.backend.service;

//import com.foodapp.backend.documents.MenuItemDocument;
import com.foodapp.backend.dtos.MenuItemRequest;
import com.foodapp.backend.dtos.MenuItemResponse;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

public interface MenuItemService{
    MenuItemResponse createMenuItem(
            String name,
            String description,
            BigDecimal price,
            Long categoryId,
            Boolean isVeg,
            Integer stockQuantity,
            MultipartFile file
    );

    List<MenuItemResponse> getAllMenuItems();

    List<MenuItemResponse> getMenuItemsByCategory(Long categoryId);

    //MenuItemResponse updateAvailability(Long id,boolean available);

    MenuItemResponse updateMenuItem(
            Long id,
            String name,
            String description,
            BigDecimal price,
            Boolean isVeg,
            Integer stockQuantity,
            Long categoryId,
            MultipartFile file
    );

    List<MenuItemResponse> getRecentlyAdded();

    List<MenuItemResponse> getTopSelling();

    void deleteMenuItem(Long id);

//    List<MenuItemDocument> search(
//            String keyword,
//            String category,
//            Boolean isVeg,
//            Double minPrice,
//            Double maxPrice
//    );
}
