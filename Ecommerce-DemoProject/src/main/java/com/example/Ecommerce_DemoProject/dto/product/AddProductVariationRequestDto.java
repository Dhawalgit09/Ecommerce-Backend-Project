package com.example.Ecommerce_DemoProject.dto.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddProductVariationRequestDto {

    @NotNull(message = "{validation.product.id.required}")
    private UUID productId;

    @NotNull(message = "{validation.product.quantity.required}")
    @Min(value = 0, message = "{validation.product.quantity.min}")
    private Integer quantityAvailable;

    @NotNull(message = "{validation.product.price.required}")
    @DecimalMin(value = "0.0", inclusive = true, message = "{validation.product.price.min}")
    private Double price;

    @NotBlank(message = "{validation.product.metadata.required}")
    private String metadata;
}
