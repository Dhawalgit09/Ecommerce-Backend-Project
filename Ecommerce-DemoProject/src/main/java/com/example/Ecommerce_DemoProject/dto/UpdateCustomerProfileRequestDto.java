package com.example.Ecommerce_DemoProject.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateCustomerProfileRequestDto {

    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    private String firstName;

    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    private String lastName;

    private String image;

    @Pattern(regexp = "^[0-9]{10}$", message = "Contact must be a valid 10 digit number")
    private String contact;
}
