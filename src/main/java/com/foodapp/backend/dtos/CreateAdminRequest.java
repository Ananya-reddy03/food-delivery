package com.foodapp.backend.dtos;


import lombok.Data;

@Data
public class CreateAdminRequest {

    private String username;
    private String email;
    private String password;
    private Long restaurantId;
}
