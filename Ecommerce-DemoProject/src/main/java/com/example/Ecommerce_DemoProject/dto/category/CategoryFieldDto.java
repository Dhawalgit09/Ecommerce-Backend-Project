package com.example.Ecommerce_DemoProject.dto.category;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategoryFieldDto {

    private UUID categoryId;

    private String categoryName;

    private List<String> parentCategoryChain;

    private List<MetadataFieldResponseDto> metadataFields;
}
