package com.foodapp.backend.dtos;

import com.foodapp.backend.entity.CouponType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponRequest {

    private String code;
    private CouponType discountType;
    private BigDecimal discountValue;

    private BigDecimal minOrderAmount;
    private BigDecimal maxDiscount;

    private LocalDateTime validFrom;
    private LocalDateTime validTill;

    private Integer usageLimit;
}
