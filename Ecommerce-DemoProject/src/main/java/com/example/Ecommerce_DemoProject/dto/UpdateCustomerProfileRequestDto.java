package com.example.Ecommerce_DemoProject.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class UpdateCustomerProfileRequestDto {

    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    private String firstName;

    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    private String lastName;

    private MultipartFile image;

    @Pattern(regexp = "^[0-9]{10}$", message = "Contact must be a valid 10 digit number")
    private String contact;
}
