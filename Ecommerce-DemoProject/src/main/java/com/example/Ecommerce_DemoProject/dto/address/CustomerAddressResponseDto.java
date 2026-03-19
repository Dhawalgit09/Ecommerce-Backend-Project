package com.example.Ecommerce_DemoProject.dto.address;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
public class CustomerAddressResponseDto {

    private UUID addressId;

    private String city;

    private String state;

    private String country;

    private String addressLine;

    private String zipCode;

    private String label;
}
