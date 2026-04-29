package com.foodapp.backend.dtos;

import lombok.Data;

@Data
public class PlaceOrderRequest {
    private Long addressId;
    private String couponCode;
}