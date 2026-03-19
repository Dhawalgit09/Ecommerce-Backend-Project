package com.example.Ecommerce_DemoProject.dto.category;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class CategoryFieldDto {

    private UUID categoryId;

    private String categoryName;

    private List<String> parentCategoryChain;

    private List<MetadataFieldResponseDto> metadataFields;
}
