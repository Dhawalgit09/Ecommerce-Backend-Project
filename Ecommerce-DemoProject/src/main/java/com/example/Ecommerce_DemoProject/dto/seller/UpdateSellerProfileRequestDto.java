package com.example.Ecommerce_DemoProject.dto.seller;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UpdateSellerProfileRequestDto {

    @Size(min = 2, max = 50, message = "{validation.seller.firstName.size}")
    private String firstName;

    @Size(min = 2, max = 50, message = "{validation.seller.lastName.size}")
    private String lastName;

    @Size(min = 2, max = 100, message = "{validation.seller.companyName.size}")
    private String companyName;

    @Pattern(regexp = "^[6-9]\\d{9}$", message = "{validation.seller.companyContact.invalid}")
    private String companyContact;

}
