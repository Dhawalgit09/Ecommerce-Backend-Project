package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.LoginResponseDto;
import com.example.Ecommerce_DemoProject.dto.RefreshTokenRequestDto;
import com.example.Ecommerce_DemoProject.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/refresh-token")
    public ResponseEntity<LoginResponseDto> refreshToken(
            @RequestBody RefreshTokenRequestDto request) {

        return ResponseEntity.ok(authService.refreshToken(request));
    }
}
