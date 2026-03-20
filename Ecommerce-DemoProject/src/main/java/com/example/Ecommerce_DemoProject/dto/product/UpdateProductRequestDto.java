package com.example.Ecommerce_DemoProject.dto.product;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateProductRequestDto {

    @Size(min = 1, message = "{validation.product.name.empty}")
    @Pattern(regexp = ".*\\S.*", message = "{validation.product.name.empty}")
    private String name;

    private String description;
    private Boolean isCancellable;
    private Boolean isReturnable;
}
