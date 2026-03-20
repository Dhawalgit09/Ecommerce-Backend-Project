package com.example.Ecommerce_DemoProject.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RefreshTokenRequestDto {

    @NotBlank(message = "{validation.token.required}")
    private String refreshToken;

}
