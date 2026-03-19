package com.example.Ecommerce_DemoProject.dto.category;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class AddCategoryMetadataFieldValuesDto {

    @NotNull(message = "Category id is required")
    private UUID categoryId;

    @NotNull(message = "Metadata field id is required")
    private UUID metadataFieldId;

    @NotEmpty(message = "At least one value must be provided")
    private List<String> values;
}
