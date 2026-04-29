package com.foodapp.backend.dtos;

import lombok.Data;

@Data
public class RiderLocationRequest {
    private Double latitude;
    private Double longitude;
}
