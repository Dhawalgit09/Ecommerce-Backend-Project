package com.example.Ecommerce_DemoProject.dto.category;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryFilterResponseDto {

    private List<MetadataFieldResponseDto> metadataFields;

    private List<String> brands;

    private PriceRangeDto priceRange;
}
