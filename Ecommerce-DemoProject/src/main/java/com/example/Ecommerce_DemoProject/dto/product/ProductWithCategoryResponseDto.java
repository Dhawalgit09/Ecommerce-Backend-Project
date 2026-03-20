package com.example.Ecommerce_DemoProject.dto.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductWithCategoryResponseDto {

    private UUID productId;
    private String name;
    private String brand;
    private Boolean isActive;
    private String categoryName;
}
