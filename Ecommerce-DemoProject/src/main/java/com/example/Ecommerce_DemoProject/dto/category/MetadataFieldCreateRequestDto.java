package com.example.Ecommerce_DemoProject.dto.category;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetadataFieldCreateRequestDto {

    @NotBlank(message = "{validation.category.field.name.required}")
    private String fieldName;
}
