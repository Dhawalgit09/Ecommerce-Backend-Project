package com.example.Ecommerce_DemoProject.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateProductVariationRequestDto {

    private Integer quantityAvailable;
    private Double price;
    private String metadata;
    private Boolean isActive;
}
