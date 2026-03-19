package com.example.Ecommerce_DemoProject.dto.admin;

import lombok.Data;

import java.util.UUID;

@Data
public class AdminSellerResponseDto {

    private UUID id;

    private String fullName;

    private String email;

    private boolean active;

    private String companyName;

    private String companyAddress;

    private String companyContact;
}
