package com.example.Ecommerce_DemoProject.dto.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRegisterRequestDto {

    @Email(message = "{validation.email.invalid}")
    @NotBlank(message = "{validation.customer.email.required}")
    private String email;

    @NotBlank(message = "{validation.customer.phone.required}")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "{validation.customer.phone.invalid}")
    private String phoneNumber;

    @NotBlank(message = "{validation.password.required}")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,15}$",
            message = "{validation.password.pattern}"
    )
    private String password;

    @NotBlank(message = "{validation.confirmPassword.required}")
    private String confirmPassword;

    @NotBlank(message = "{validation.customer.firstName.required}")
    private String firstName;

    @NotBlank(message = "{validation.customer.lastName.required}")
    private String lastName;
}
