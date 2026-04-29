package com.foodapp.backend.service;

import com.foodapp.backend.dtos.ReviewRequest;
import com.foodapp.backend.dtos.ReviewResponse;
import com.foodapp.backend.entity.*;
import com.foodapp.backend.repository.OrderRepository;
import com.foodapp.backend.repository.ReviewRepository;
import com.foodapp.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    // ================= ADD REVIEW =================
    @Override
    public void addReview(UUID userId, ReviewRequest request) {

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // ✅ Ownership check
        if (!order.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        // ✅ Only after delivery
        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new RuntimeException("Review allowed only after delivery");
        }

        // ✅ Check item exists in order
        MenuItem menuItem = order.getOrderItems().stream()
                .filter(i -> i.getMenuItem().getId().equals(request.getMenuItemId()))
                .map(OrderItem::getMenuItem)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Item not in order"));

        boolean alreadyReviewed = reviewRepository
                .existsByUserIdAndMenuItemIdAndOrderId(
                        userId,
                        request.getMenuItemId(),
                        request.getOrderId()
                );

        if (alreadyReviewed) {
            throw new RuntimeException("Already reviewed");
        }

        // ✅ Save review
        Review review = Review.builder()
                .userId(userId)
                .menuItem(menuItem)
                .order(order)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        reviewRepository.save(review);
    }

    // ================= GET REVIEWS =================
    @Override
    public List<ReviewResponse> getReviews(Long menuItemId) {

        return reviewRepository.findByMenuItemId(menuItemId)
                .stream()
                .map(r -> {
                    User user = userRepository.findById(r.getUserId()).orElse(null);

                    return ReviewResponse.builder()
                            .userName(user != null ? user.getUsername() : "User")
                            .rating(r.getRating())
                            .comment(r.getComment())
                            .createdAt(r.getCreatedAt())
                            .build();
                })
                .toList();
    }
}