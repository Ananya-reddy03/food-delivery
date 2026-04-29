package com.foodapp.backend.dtos;

import lombok.Data;

@Data
public class PaymentVerifyRequest {
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private String razorpaySignature;

    private Long addressId;
    private String couponCode;
}