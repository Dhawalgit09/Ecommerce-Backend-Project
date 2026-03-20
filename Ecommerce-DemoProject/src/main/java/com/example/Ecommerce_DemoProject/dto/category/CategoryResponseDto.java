package com.example.Ecommerce_DemoProject.dto.category;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategoryResponseDto {

    private UUID id;

    private String name;

    private List<String> parentHierarchy;

    private List<String> childCategories;

    private Map<String, List<String>> metadataFields;
}
