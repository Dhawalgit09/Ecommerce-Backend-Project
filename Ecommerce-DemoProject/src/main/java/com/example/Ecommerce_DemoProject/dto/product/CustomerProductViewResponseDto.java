package com.example.Ecommerce_DemoProject.dto.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerProductViewResponseDto {

    private UUID productId;
    private String name;
    private String brand;
    private String description;
    private String categoryName;

    private List<ProductVariationResponseDto> variations;
}
