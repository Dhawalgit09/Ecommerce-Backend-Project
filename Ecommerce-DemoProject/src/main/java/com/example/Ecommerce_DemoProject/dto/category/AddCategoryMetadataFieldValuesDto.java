package com.example.Ecommerce_DemoProject.dto.category;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class AddCategoryMetadataFieldValuesDto {

    @NotNull(message = "{validation.category.id.required}")
    private UUID categoryId;

    @NotNull(message = "{validation.metadata.field.id.required}")
    private UUID metadataFieldId;

    @NotEmpty(message = "{validation.metadata.values.required}")
    private List<String> values;
}
