package com.example.Ecommerce_DemoProject.dto.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponseDto {

    private UUID productId;
    private String name;
    private String brand;
    private Boolean isActive;
}
