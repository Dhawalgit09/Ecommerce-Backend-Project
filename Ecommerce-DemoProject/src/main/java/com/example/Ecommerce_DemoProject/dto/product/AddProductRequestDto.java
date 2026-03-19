package com.example.Ecommerce_DemoProject.dto.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddProductRequestDto {

    @NotBlank(message = "{validation.product.name.required}")
    private String name;

    @NotBlank(message = "{validation.product.brand.required}")
    private String brand;

    private String description;

    @NotNull(message = "{validation.product.category.required}")
    private UUID categoryId;

    private Boolean isCancellable;

    private Boolean isReturnable;
}
