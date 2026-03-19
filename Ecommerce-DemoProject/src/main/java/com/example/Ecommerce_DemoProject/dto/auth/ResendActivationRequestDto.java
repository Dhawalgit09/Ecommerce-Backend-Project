package com.example.Ecommerce_DemoProject.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class ResendActivationRequestDto {

    @NotBlank(message = "{validation.auth.email.required}")
    @Email(message = "{validation.email.invalid}")
    private String email;
}
