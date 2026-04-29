package com.foodapp.backend.service;

import com.foodapp.backend.dtos.CouponRequest;
import com.foodapp.backend.dtos.CouponValidationRequest;
import com.foodapp.backend.dtos.CouponValidationResponse;
import com.foodapp.backend.entity.Coupon;
import com.foodapp.backend.entity.CouponType;
import com.foodapp.backend.exception.BadRequestException;
import com.foodapp.backend.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;

    //  CREATE COUPON
    @Override
    public Coupon createCoupon(CouponRequest request) {

        Coupon coupon = Coupon.builder()
                .code(request.getCode().toUpperCase())
                .discountType(request.getDiscountType())
                .discountValue(request.getDiscountValue())
                .minOrderAmount(request.getMinOrderAmount())
                .maxDiscount(request.getMaxDiscount())
                .validFrom(request.getValidFrom())
                .validTill(request.getValidTill())
                .usageLimit(request.getUsageLimit())
                .usedCount(0)
                .isActive(true)
                .build();

        return couponRepository.save(coupon);
    }

    // GET ACTIVE COUPONS
    @Override
    public List<Coupon> getActiveCoupons() {
        return couponRepository.findByIsActiveTrue();
    }

    // VALIDATE COUPON (IMPORTANT)
    @Override
    public CouponValidationResponse validateCoupon(CouponValidationRequest request) {

        Coupon coupon = couponRepository
                .findByCode(request.getCode().toUpperCase())
                .orElseThrow(() -> new BadRequestException("Invalid coupon"));

        BigDecimal total = request.getCartAmount();

        if (!coupon.isActive()) {
            throw new BadRequestException("Coupon inactive");
        }

        if (coupon.getValidFrom() != null &&
                coupon.getValidFrom().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Coupon not started yet");
        }

        if (coupon.getValidTill() != null &&
                coupon.getValidTill().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Coupon expired");
        }

        if (coupon.getUsageLimit() != null &&
                coupon.getUsedCount() >= coupon.getUsageLimit()) {
            throw new BadRequestException("Coupon usage exceeded");
        }

        if (coupon.getMinOrderAmount() != null &&
                total.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new BadRequestException("Minimum order amount not met");
        }

        BigDecimal discount;

        if (coupon.getDiscountType() == CouponType.PERCENTAGE) {
            discount = total.multiply(coupon.getDiscountValue())
                    .divide(new BigDecimal("100"));
        } else {
            discount = coupon.getDiscountValue();
        }

        if (coupon.getMaxDiscount() != null) {
            discount = discount.min(coupon.getMaxDiscount());
        }

        BigDecimal deliveryFee = total.compareTo(new BigDecimal("200")) < 0
                ? new BigDecimal("100")
                : BigDecimal.ZERO;

        BigDecimal finalAmount = total.subtract(discount).add(deliveryFee);

        return CouponValidationResponse.builder()
                .valid(true)
                .discount(discount)
                .finalAmount(finalAmount)
                .message("Coupon applied successfully")
                .build();
    }
}