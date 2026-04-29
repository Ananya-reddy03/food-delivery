package com.foodapp.backend.controller;

import com.foodapp.backend.dtos.CouponRequest;
import com.foodapp.backend.dtos.CouponValidationRequest;
import com.foodapp.backend.dtos.CouponValidationResponse;
import com.foodapp.backend.entity.Coupon;
import com.foodapp.backend.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<Coupon> getActiveCoupons() {
        return couponService.getActiveCoupons();
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public Coupon createCoupon(@RequestBody CouponRequest request) {
        return couponService.createCoupon(request);
    }

    @PostMapping("/validate")
    @PreAuthorize("hasRole('CUSTOMER')")
    public CouponValidationResponse validateCoupon(@RequestBody CouponValidationRequest request) {
        return couponService.validateCoupon(request);
    }

}