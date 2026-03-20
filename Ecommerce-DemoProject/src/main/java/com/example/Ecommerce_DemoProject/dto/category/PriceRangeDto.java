package com.example.Ecommerce_DemoProject.dto.category;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PriceRangeDto {
    private Double minPrice;

    private Double maxPrice;
}
