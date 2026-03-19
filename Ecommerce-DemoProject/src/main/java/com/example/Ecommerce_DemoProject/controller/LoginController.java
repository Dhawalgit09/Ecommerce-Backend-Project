package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.auth.LoginRequestDto;
import com.example.Ecommerce_DemoProject.dto.auth.LoginResponseDto;
import com.example.Ecommerce_DemoProject.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/login")
public class LoginController {

    private final AuthService loginService;

    public LoginController(AuthService loginService) {
        this.loginService = loginService;
    }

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
