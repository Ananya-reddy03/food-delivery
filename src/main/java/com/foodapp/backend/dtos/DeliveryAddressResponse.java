package com.foodapp.backend.dtos;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DeliveryAddressResponse {

    private String fullName;
    private String phone;

    private String street;
    private String city;
    private String state;
    private String pinCode;
    private String country;
}
