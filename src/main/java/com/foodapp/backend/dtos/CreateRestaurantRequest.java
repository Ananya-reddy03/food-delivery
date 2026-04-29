package com.foodapp.backend.dtos;


import lombok.Data;

@Data
public class CreateRestaurantRequest {

    private String name;        // Burger King Kukatpally
    private String phoneNumber;
    private String email;

    private String street;
    private String city;
    private String state;
    private String pinCode;
    private String country;

    private Double latitude;
    private Double longitude;
}