package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.auth.ForgotPasswordRequestDto;
import com.example.Ecommerce_DemoProject.dto.auth.LoginRequestDto;
import com.example.Ecommerce_DemoProject.dto.auth.LoginResponseDto;
import com.example.Ecommerce_DemoProject.dto.auth.RefreshTokenRequestDto;
import com.example.Ecommerce_DemoProject.dto.auth.ResetPasswordRequestDto;
import com.example.Ecommerce_DemoProject.dto.common.ApiResponseDto;
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import com.example.Ecommerce_DemoProject.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final MessageResolver messageResolver;

    public AuthController(AuthService authService, MessageResolver messageResolver) {
        this.authService = authService;
        this.messageResolver = messageResolver;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(
            @Valid @RequestBody LoginRequestDto request
    ) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponseDto> logout(HttpServletRequest request) {

        authService.logout(request.getHeader("Authorization"));
        ApiResponseDto response =
                new ApiResponseDto(
                        messageResolver.getMessage("success.auth.logout"),
                        200,
                        LocalDateTime.now()
                );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<LoginResponseDto> refreshToken(
            @RequestBody RefreshTokenRequestDto request) {

        return ResponseEntity.ok(authService.refreshToken(request));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponseDto> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequestDto requestDto) {

        authService.generateResetToken(requestDto);

        ApiResponseDto response =
                new ApiResponseDto(
                        messageResolver.getMessage("success.auth.forgotPassword"),
                        200,
                        LocalDateTime.now()
                );

        return ResponseEntity.ok(response);
    }


    @PutMapping("/reset-password")
    public ResponseEntity<ApiResponseDto> resetPassword(
            @Valid @RequestBody ResetPasswordRequestDto requestDto){

        authService.resetPassword(requestDto);

        ApiResponseDto response =
                new ApiResponseDto(
                        messageResolver.getMessage("success.auth.resetPassword"),
                        200,
                        LocalDateTime.now()
                );

        return ResponseEntity.ok(response);
    }
}
