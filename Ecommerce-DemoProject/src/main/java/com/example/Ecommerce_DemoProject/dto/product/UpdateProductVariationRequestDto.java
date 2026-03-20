package com.example.Ecommerce_DemoProject.dto.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateProductVariationRequestDto {

    @Min(value = 0, message = "{validation.product.quantity.min}")
    private Integer quantityAvailable;

    @DecimalMin(value = "0.0", inclusive = false, message = "{validation.product.price.min}")
    private Double price;

    @Pattern(regexp = ".*\\S.*", message = "{validation.product.metadata.required}")
    private String metadata;
    private Boolean isActive;
}
