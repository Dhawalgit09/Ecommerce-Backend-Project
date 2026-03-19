package com.example.Ecommerce_DemoProject.dto.category;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateCategoryDto {

    @NotBlank(message = "{validation.category.name.blank}")
    private String name;

    private UUID parentCategoryId;
}
