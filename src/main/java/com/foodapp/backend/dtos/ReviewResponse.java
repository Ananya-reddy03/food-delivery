package com.foodapp.backend.dtos;

import lombok.*;

import java.time.LocalDateTime;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewResponse {

    private String userName;

    private Long menuItemId; // ✅ useful for order response

    private int rating;

    private String comment;

    private LocalDateTime createdAt;
}