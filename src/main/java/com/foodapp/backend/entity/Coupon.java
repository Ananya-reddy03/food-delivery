package com.foodapp.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "coupons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Enumerated(EnumType.STRING)
    private CouponType discountType;

    private BigDecimal discountValue;

    private BigDecimal minOrderAmount;

    private BigDecimal maxDiscount;

    private LocalDateTime validFrom;

    private LocalDateTime validTill;

    private Integer usageLimit;

    private Integer usedCount;

    private boolean isActive;

    // 🔗 One Coupon → Many Orders
    @JsonIgnore
    @OneToMany(mappedBy = "coupon")
    private List<Order> orders;
}