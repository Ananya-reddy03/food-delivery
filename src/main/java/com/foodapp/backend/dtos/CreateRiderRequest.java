package com.foodapp.backend.dtos;


import lombok.Data;

@Data
public class CreateRiderRequest {

    private String username;
    private String email;
    private String password;

    private String vehicleType;
    private String vehicleNumber;
}
