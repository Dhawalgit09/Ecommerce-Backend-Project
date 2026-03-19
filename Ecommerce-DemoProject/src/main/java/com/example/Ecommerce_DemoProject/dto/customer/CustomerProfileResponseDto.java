package com.example.Ecommerce_DemoProject.dto.customer;

import com.example.Ecommerce_DemoProject.dto.address.CustomerAddressResponseDto;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class CustomerProfileResponseDto {

    private UUID id;

    private String firstName;
    private String lastName;

    private Boolean isActive;

    private String contact;

    private String image;

    private List<CustomerAddressResponseDto> addresses;
}
