package com.foodapp.backend.dtos;


import lombok.*;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CartRequest {

    private UUID userId;

    private Long menuItemId;
}