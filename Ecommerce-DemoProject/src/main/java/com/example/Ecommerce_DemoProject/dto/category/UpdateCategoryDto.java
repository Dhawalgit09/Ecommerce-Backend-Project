package com.example.Ecommerce_DemoProject.dto.category;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateCategoryDto {
    
    @NotBlank(message = "{validation.category.name.required}")
    private String name;
}
