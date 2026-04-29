package com.foodapp.backend.dtos;

import com.foodapp.backend.entity.AddressType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AddressResponse {

    private Long id;

    private String fullName;
    private String phoneNumber;

    private String street;
    private String city;
    private String state;
    private String pinCode;
    private String country;

    private AddressType type;

    private boolean isDefault;
}