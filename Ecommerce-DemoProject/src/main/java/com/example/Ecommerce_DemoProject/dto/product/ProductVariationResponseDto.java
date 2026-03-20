package com.example.Ecommerce_DemoProject.dto.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductVariationResponseDto {

    private UUID id;
    private UUID productId;
    private Integer quantityAvailable;
    private Double price;
    private Map<String, String> metadata;
    private String primaryImageName;
}
