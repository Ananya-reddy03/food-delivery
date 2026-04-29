package com.foodapp.backend.service;


import com.foodapp.backend.dtos.CategoryResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


public interface CategoryService {

    CategoryResponse createCategory(String name, MultipartFile file);

    List<CategoryResponse> getAllCategories();

    CategoryResponse getCategoryById(Long id);

    CategoryResponse updateCategoryStatus(Long id, boolean active);

    CategoryResponse updateCategory(Long id, String name, MultipartFile file);

    void deleteCategory(Long id);
}