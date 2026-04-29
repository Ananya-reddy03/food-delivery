package com.foodapp.backend.dtos;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CouponValidationRequest {
    private String code;
    private BigDecimal cartAmount;
}
