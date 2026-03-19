package com.example.Ecommerce_DemoProject.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDto {

    @Email(message = "{validation.email.invalid}")
    @NotBlank(message = "{validation.auth.email.required}")
    private String email;

    @NotBlank(message = "{validation.auth.password.required}")
    private String password;
}
