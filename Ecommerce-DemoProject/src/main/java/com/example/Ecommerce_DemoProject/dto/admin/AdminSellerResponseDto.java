package com.example.Ecommerce_DemoProject.dto.admin;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminSellerResponseDto {

    private UUID id;

    private String fullName;

    private String email;

    private boolean active;

    private String companyName;

    private String companyAddress;

    private String companyContact;
}
