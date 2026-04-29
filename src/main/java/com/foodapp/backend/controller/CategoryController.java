package com.foodapp.backend.controller;

import com.foodapp.backend.dtos.CategoryResponse;
import com.foodapp.backend.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public CategoryResponse create(
            @RequestParam String name,
            @RequestPart MultipartFile file
    ) {
        return categoryService.createCategory(name, file);
    }

    @GetMapping
    public List<CategoryResponse> getAll() {
        return categoryService.getAllCategories();
    }

    @GetMapping("/{id}")
    public CategoryResponse getOne(@PathVariable Long id) {
        return categoryService.getCategoryById(id);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public CategoryResponse updateStatus(
            @PathVariable Long id,
            @RequestParam boolean active
    ) {
        return categoryService.updateCategoryStatus(id, active);
    }

    @PutMapping(value="/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public CategoryResponse update(
            @PathVariable Long id,
            @RequestParam(required = false) String name,
            @RequestPart(required = false) MultipartFile file
    ) {
        return categoryService.updateCategory(id, name, file);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public String delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return "Category deleted successfully";
    }
}