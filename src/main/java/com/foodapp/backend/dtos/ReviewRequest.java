package com.foodapp.backend.dtos;

import lombok.Data;

@Data
public class ReviewRequest {
    private Long orderId;
    private Long menuItemId;
    private int rating;
    private String comment;
}
