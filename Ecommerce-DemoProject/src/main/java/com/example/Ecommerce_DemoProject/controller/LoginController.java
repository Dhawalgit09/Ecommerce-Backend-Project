package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.LoginRequestDto;
import com.example.Ecommerce_DemoProject.dto.LoginResponseDto;
import com.example.Ecommerce_DemoProject.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/login")
@RequiredArgsConstructor
public class LoginController {

    private final AuthService loginService;

    @PostMapping("/customer")
    public ResponseEntity<LoginResponseDto> customerLogin(
            @Valid @RequestBody LoginRequestDto request
    ) {
        return ResponseEntity.ok(loginService.loginCustomer(request));
    }

    @PostMapping("/seller")
    public ResponseEntity<LoginResponseDto> sellerLogin(
            @Valid @RequestBody LoginRequestDto request
    ) {
        return ResponseEntity.ok(loginService.loginSeller(request));
    }

    @PostMapping("/admin")
    public ResponseEntity<LoginResponseDto> adminLogin(
            @Valid @RequestBody LoginRequestDto request
    ) {
        return ResponseEntity.ok(loginService.loginAdmin(request));
    }
}