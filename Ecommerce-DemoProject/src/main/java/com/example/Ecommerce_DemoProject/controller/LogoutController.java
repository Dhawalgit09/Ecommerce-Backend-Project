package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.common.ApiResponseDto;
import com.example.Ecommerce_DemoProject.exception.TokenAlreadyLoggedOutException;
import com.example.Ecommerce_DemoProject.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/logout")
public class LogoutController {

    private final AuthService authService;

    public LogoutController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/customer")
    public ResponseEntity<ApiResponseDto> logoutCustomer(HttpServletRequest request) {

        authService.logout(request.getHeader("Authorization"));
        ApiResponseDto response = new ApiResponseDto(
                "Customer logged out successfully",
                200,
                LocalDateTime.now()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/seller")
    public ResponseEntity<ApiResponseDto> logoutSeller(HttpServletRequest request) {

        authService.logout(request.getHeader("Authorization"));
        ApiResponseDto response = new ApiResponseDto(
                "Seller logged out successfully",
                200,
                LocalDateTime.now()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/admin")
    public ResponseEntity<ApiResponseDto> logoutAdmin(HttpServletRequest request) {

        System.out.println("Reached controller");
        authService.logout(request.getHeader("Authorization"));

        ApiResponseDto response = new ApiResponseDto(
                "Admin logged out successfully",
                200,
                LocalDateTime.now()
        );

        return ResponseEntity.ok(response);
    }
}
