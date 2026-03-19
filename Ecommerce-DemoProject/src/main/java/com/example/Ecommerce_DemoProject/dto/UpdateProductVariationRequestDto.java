package com.example.Ecommerce_DemoProject.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateProductVariationRequestDto {

    private Integer quantityAvailable;
    private Double price;
    private Map<String, Object> metadata;
    private String primaryImageName;
    private List<String> secondaryImages;
    private Boolean isActive;
}
