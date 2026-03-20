package com.example.Ecommerce_DemoProject.dto.address;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerAddressResponseDto {

    private UUID addressId;

    private String city;

    private String state;

    private String country;

    private String addressLine;

    private String zipCode;

    private String label;
}
