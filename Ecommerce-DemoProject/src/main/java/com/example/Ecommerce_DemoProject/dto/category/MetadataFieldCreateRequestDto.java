package com.example.Ecommerce_DemoProject.dto.category;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MetadataFieldCreateRequestDto {

    @NotBlank(message = "Field name cannot be empty")
    private String fieldName;
}
