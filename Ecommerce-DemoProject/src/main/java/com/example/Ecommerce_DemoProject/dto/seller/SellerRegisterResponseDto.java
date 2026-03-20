package com.example.Ecommerce_DemoProject.dto.seller;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SellerRegisterResponseDto {

    private String message;

    private String email;

    private String companyName;
}
