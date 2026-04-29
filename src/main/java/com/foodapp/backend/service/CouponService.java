package com.foodapp.backend.service;

import com.foodapp.backend.dtos.CouponRequest;
import com.foodapp.backend.dtos.CouponValidationRequest;
import com.foodapp.backend.dtos.CouponValidationResponse;
import com.foodapp.backend.entity.Coupon;

import java.util.List;


public interface CouponService {

    Coupon createCoupon(CouponRequest request);

    List<Coupon> getActiveCoupons();

    CouponValidationResponse validateCoupon(CouponValidationRequest request);
}