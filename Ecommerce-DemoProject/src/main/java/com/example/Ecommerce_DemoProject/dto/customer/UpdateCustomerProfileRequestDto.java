package com.example.Ecommerce_DemoProject.dto.customer;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateCustomerProfileRequestDto {

    @Size(min = 2, max = 50, message = "{validation.customer.firstName.size}")
    private String firstName;

    @Size(min = 2, max = 50, message = "{validation.customer.lastName.size}")
    private String lastName;

    @Pattern(regexp = "^[0-9]{10}$", message = "{validation.customer.contact.invalid}")
    private String contact;
}
