package com.foodapp.backend.controller;

//import com.foodapp.backend.documents.MenuItemDocument;
import com.foodapp.backend.dtos.MenuItemResponse;
import com.foodapp.backend.service.MenuItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/menu-items")
@RequiredArgsConstructor
public class MenuItemController {

    private final MenuItemService service;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public MenuItemResponse create(
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam BigDecimal price,
            @RequestParam Long categoryId,
            @RequestParam Boolean isVeg,
            @RequestPart MultipartFile file
    ) {
        return service.createMenuItem(
                name, description, price,
                categoryId, isVeg, 0, file
        );
    }

    @PutMapping(value="/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public MenuItemResponse update(
            @PathVariable Long id,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) BigDecimal price,
            @RequestParam(required = false) Boolean isVeg,
            @RequestParam(required = false) Long categoryId,
            @RequestPart(required = false) MultipartFile file
    ) {
        return service.updateMenuItem(
                id,name,description,price,isVeg,null,categoryId,file
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        service.deleteMenuItem(id);
        return ResponseEntity.ok("Deleted");
    }

    @GetMapping
    public List<MenuItemResponse> getAll() {
        return service.getAllMenuItems();
    }

    @GetMapping("/category/{categoryId}")
    public List<MenuItemResponse> byCategory(@PathVariable Long categoryId) {
        return service.getMenuItemsByCategory(categoryId);
    }

//    @GetMapping("/search")
//    public List<MenuItemDocument> search(
//            @RequestParam(required = false) String keyword,
//            @RequestParam(required = false) String category,
//            @RequestParam(required = false) Boolean isVeg,
//            @RequestParam(required = false) Double minPrice,
//            @RequestParam(required = false) Double maxPrice
//    ) {
//        return service.search(keyword,category,isVeg,minPrice,maxPrice);
//    }

    @GetMapping("/recent")
    public List<MenuItemResponse> recent() {
        return service.getRecentlyAdded();
    }

    @GetMapping("/top-selling")
    public List<MenuItemResponse> topSelling() {
        return service.getTopSelling();
    }
}