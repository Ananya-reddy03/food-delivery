package com.foodapp.backend.service;

import com.foodapp.backend.dtos.CategoryResponse;
import com.foodapp.backend.entity.Category;
import com.foodapp.backend.exception.BadRequestException;
import com.foodapp.backend.exception.ResourceNotFoundException;
import com.foodapp.backend.repository.CategoryRepository;
import com.foodapp.backend.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final S3Service s3Service;

    @Override
    public CategoryResponse createCategory(String name, MultipartFile file) {

        if (name == null || name.trim().isEmpty()) {
            throw new BadRequestException("Category name required");
        }

        String trimmed = name.trim();

        categoryRepository.findByName(trimmed)
                .ifPresent(c -> {
                    throw new BadRequestException("Category already exists");
                });

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Image required");
        }

        validateImage(file);

        String imageUrl = s3Service.uploadFile(file);

        Category category = Category.builder()
                .name(trimmed)
                .imageUrl(imageUrl)
                .isActive(true)
                .build();

        return map(categoryRepository.save(category));
    }

    @Override
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::map)
                .toList();
    }

    @Override
    public CategoryResponse getCategoryById(Long id) {
        return map(getEntity(id));
    }

    @Override
    public CategoryResponse updateCategoryStatus(Long id, boolean active) {

        Category category = getEntity(id);
        category.setActive(active);

        return map(categoryRepository.save(category));
    }

    @Override
    public CategoryResponse updateCategory(Long id, String name, MultipartFile file) {

        Category category = getEntity(id);

        if (name != null && !name.trim().isEmpty()) {
            category.setName(name.trim());
        }

        if (file != null && !file.isEmpty()) {

            validateImage(file);

            if (category.getImageUrl() != null) {
                s3Service.deleteFile(category.getImageUrl());
            }

            category.setImageUrl(s3Service.uploadFile(file));
        }

        return map(categoryRepository.save(category));
    }

    @Override
    public void deleteCategory(Long id) {

        Category category = getEntity(id);

        if (menuItemRepository.existsByCategoryId(id)) {
            throw new BadRequestException(
                    "Cannot delete category. Products exist under this category."
            );
        }

        if (category.getImageUrl() != null) {
            s3Service.deleteFile(category.getImageUrl());
        }

        categoryRepository.delete(category);
    }

    private Category getEntity(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));
    }

    private void validateImage(MultipartFile file) {

        if (file.getContentType() == null ||
                !file.getContentType().startsWith("image")) {
            throw new BadRequestException("Only image allowed");
        }

        if (file.getSize() > 2 * 1024 * 1024) {
            throw new BadRequestException("Max size 2MB");
        }
    }

    private CategoryResponse map(Category c) {
        return CategoryResponse.builder()
                .id(c.getId())
                .name(c.getName())
                .imageUrl(c.getImageUrl())
                .isActive(c.isActive())
                .build();
    }
}