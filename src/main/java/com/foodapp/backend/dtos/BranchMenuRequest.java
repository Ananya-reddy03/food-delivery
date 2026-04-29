package com.foodapp.backend.dtos;


import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BranchMenuRequest {

    private Long menuItemId;
    private BigDecimal price;
    private Integer stockQuantity;
    private Integer preparationTimeMinutes;
}
