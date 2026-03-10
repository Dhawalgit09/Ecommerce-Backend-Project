package com.example.Ecommerce_DemoProject.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class AdminCustomerResponseDto {

    private UUID id;
    private String fullName;
    private String email;
    private boolean isActive;

}
