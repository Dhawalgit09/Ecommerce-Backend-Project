package com.example.Ecommerce_DemoProject.dto.category;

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
public class CustomerCategoryResponseDto {

    private UUID categoryId;

    private String categoryName;

    private List<String> metadataFields;

    private List<String> parentCategoryChain;
}
