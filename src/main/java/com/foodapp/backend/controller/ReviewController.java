package com.foodapp.backend.controller;

import com.foodapp.backend.dtos.ReviewRequest;
import com.foodapp.backend.dtos.ReviewResponse;
import com.foodapp.backend.security.CustomUserPrincipal;
import com.foodapp.backend.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@PreAuthorize("hasRole('CUSTOMER')")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public String addReview(
            @AuthenticationPrincipal CustomUserPrincipal user,
            @RequestBody ReviewRequest request
    ) {
        reviewService.addReview(user.getUserId(), request);
        return "Review added successfully";
    }

    @GetMapping("/{menuItemId}")
    public List<ReviewResponse> getReviews(@PathVariable Long menuItemId) {
        return reviewService.getReviews(menuItemId);
    }
}