package com.foodapp.backend.service;

import com.foodapp.backend.dtos.OrderResponse;
import com.foodapp.backend.dtos.PaymentVerifyRequest;
import com.foodapp.backend.dtos.RazorpayOrderResponse;

import java.util.UUID;

public interface PaymentService {

    RazorpayOrderResponse createOrder(UUID userId, Long addressId,String couponCode) throws Exception;

    OrderResponse verifyPayment(UUID userId, PaymentVerifyRequest request);
}