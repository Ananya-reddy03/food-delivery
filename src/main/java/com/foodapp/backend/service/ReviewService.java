package com.foodapp.backend.service;

import com.foodapp.backend.dtos.ReviewRequest;
import com.foodapp.backend.dtos.ReviewResponse;

import java.util.List;
import java.util.UUID;

public interface ReviewService {

    void addReview(UUID userId, ReviewRequest request);

    List<ReviewResponse> getReviews(Long menuItemId);
}
