package com.example.Ecommerce_DemoProject.dto.address;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AddressUpdateRequestDto {

    @NotBlank(message = "{validation.address.line.required}")
    private String addressLine;

    @NotBlank(message = "{validation.address.city.required}")
    private String city;

    @NotBlank(message = "{validation.address.state.required}")
    private String state;

    @NotBlank(message = "{validation.address.country.required}")
    private String country;

    @NotBlank(message = "{validation.address.zip.required}")
    private String zipCode;

    @NotBlank(message = "{validation.address.label.required}")
    private String label;
}
