package com.foodapp.backend.service;

//import com.foodapp.backend.documents.MenuItemDocument;
import com.foodapp.backend.dtos.MenuItemResponse;
import com.foodapp.backend.entity.Category;
import com.foodapp.backend.entity.MenuItem;
import com.foodapp.backend.exception.BadRequestException;
import com.foodapp.backend.exception.ResourceNotFoundException;
import com.foodapp.backend.repository.CategoryRepository;
import com.foodapp.backend.repository.MenuItemRepository;
//import com.foodapp.backend.repository.MenuItemSearchRepository;
import com.foodapp.backend.repository.OrderItemRepository;
import com.foodapp.backend.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuItemServiceImpl implements MenuItemService {

    private final CategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final OrderItemRepository orderItemRepository;
    private final ReviewRepository reviewRepository;
    //private final MenuItemSearchRepository searchRepository;
    //private final ElasticsearchOperations elasticsearchOperations;
    private final S3Service s3Service;

    @Override
    public MenuItemResponse createMenuItem(
            String name,
            String description,
            BigDecimal price,
            Long categoryId,
            Boolean isVeg,
            Integer stockQuantity,
            MultipartFile file
    ) {

        if (name == null || name.trim().isEmpty()) {
            throw new BadRequestException("Menu item name is required");
        }

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Image is required");
        }

        validateImageFile(file);

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));

        String imageUrl = s3Service.uploadFile(file);

        MenuItem item = MenuItem.builder()
                .name(name.trim())
                .description(description)
                .imageUrl(imageUrl)
                .isVeg(Boolean.TRUE.equals(isVeg))
                .category(category)
                .build();

        MenuItem saved = menuItemRepository.save(item);

        //searchRepository.save(mapToDocument(saved));

        return mapToResponse(saved);
    }

    @Override
    public MenuItemResponse updateMenuItem(
            Long id,
            String name,
            String description,
            BigDecimal price,
            Boolean isVeg,
            Integer stockQuantity,
            Long categoryId,
            MultipartFile file
    ) {

        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Menu item not found"));

        if (name != null && !name.trim().isEmpty()) {
            item.setName(name.trim());
        }

        if (description != null) {
            item.setDescription(description);
        }

        if (isVeg != null) {
            item.setVeg(isVeg);
        }

        if (categoryId != null) {

            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Category not found"));

            item.setCategory(category);
        }

        if (file != null && !file.isEmpty()) {

            validateImageFile(file);

            if (item.getImageUrl() != null) {
                s3Service.deleteFile(item.getImageUrl());
            }

            String newImageUrl = s3Service.uploadFile(file);

            item.setImageUrl(newImageUrl);
        }

        MenuItem updated = menuItemRepository.save(item);

        //searchRepository.save(mapToDocument(updated));

        return mapToResponse(updated);
    }

    @Override
    public void deleteMenuItem(Long id) {

        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Menu item not found"));

        if (item.getImageUrl() != null) {
            s3Service.deleteFile(item.getImageUrl());
        }

        menuItemRepository.delete(item);

        //searchRepository.deleteById(String.valueOf(id));
    }

    @Override
    public List<MenuItemResponse> getAllMenuItems() {

        return menuItemRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<MenuItemResponse> getMenuItemsByCategory(Long categoryId) {

        return menuItemRepository.findByCategoryId(categoryId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<MenuItemResponse> getRecentlyAdded() {

        return menuItemRepository.findTop10ByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<MenuItemResponse> getTopSelling() {

        List<Object[]> results =
                orderItemRepository.findTopSellingItems(
                        PageRequest.of(0, 10)
                );

        List<Long> ids = results.stream()
                .map(row -> (Long) row[0])
                .toList();

        return menuItemRepository.findAllById(ids)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

//    @Override
//    public List<MenuItemDocument> search(
//            String keyword,
//            String category,
//            Boolean isVeg,
//            Double minPrice,
//            Double maxPrice
//    ) {
//
//        Criteria criteria = new Criteria();
//
//        if (keyword != null && !keyword.isBlank()) {
//            criteria = criteria.or("name").matches(keyword)
//                    .or("description").matches(keyword)
//                    .or("categoryName").matches(keyword);
//        }
//
//        if (category != null && !category.isBlank()) {
//            criteria = criteria.and("categoryName").is(category);
//        }
//
//        if (isVeg != null) {
//            criteria = criteria.and("isVeg").is(isVeg);
//        }
//
//        CriteriaQuery query = new CriteriaQuery(criteria);
//
//        SearchHits<MenuItemDocument> hits =
//                elasticsearchOperations.search(
//                        query,
//                        MenuItemDocument.class
//                );
//
//        return hits.stream()
//                .map(SearchHit::getContent)
//                .toList();
//    }

    private void validateImageFile(MultipartFile file) {

        String contentType = file.getContentType();

        if (contentType == null ||
                !contentType.startsWith("image")) {
            throw new BadRequestException(
                    "Only image files are allowed"
            );
        }

        long maxSize = 2 * 1024 * 1024;

        if (file.getSize() > maxSize) {
            throw new BadRequestException(
                    "Image size must be below 2MB"
            );
        }
    }

    private MenuItemResponse mapToResponse(MenuItem item) {

        Double avgRating =
                reviewRepository.getAverageRating(item.getId());

        int reviewCount =
                reviewRepository.countByMenuItemId(item.getId());

        return MenuItemResponse.builder()
                .id(item.getId())
                .name(item.getName())
                .description(item.getDescription())
                .imageUrl(item.getImageUrl())
                .isVeg(item.isVeg())
                .categoryId(item.getCategory().getId())
                .averageRating(avgRating != null ? avgRating : 0.0)
                .totalReviews(reviewCount)
                .build();
    }

//    private MenuItemDocument mapToDocument(MenuItem item) {
//
//        return MenuItemDocument.builder()
//                .id(String.valueOf(item.getId()))
//                .name(item.getName())
//                .description(item.getDescription())
//                .categoryName(item.getCategory().getName())
//                .isVeg(item.isVeg())
//                .build();
//    }
}