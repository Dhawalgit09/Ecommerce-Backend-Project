package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.auth.ForgotPasswordRequestDto;
import com.example.Ecommerce_DemoProject.dto.auth.LoginRequestDto;
import com.example.Ecommerce_DemoProject.dto.auth.LoginResponseDto;
import com.example.Ecommerce_DemoProject.dto.auth.RefreshTokenRequestDto;
import com.example.Ecommerce_DemoProject.dto.auth.ResetPasswordRequestDto;
import com.example.Ecommerce_DemoProject.exception.TokenAlreadyLoggedOutException;

public interface AuthService {

    LoginResponseDto loginCustomer(LoginRequestDto request);

    LoginResponseDto loginSeller(LoginRequestDto request);

    LoginResponseDto loginAdmin(LoginRequestDto request);

    LoginResponseDto refreshToken(RefreshTokenRequestDto request);

    void logout(String token) throws TokenAlreadyLoggedOutException;

    void generateResetToken(ForgotPasswordRequestDto requestDto);

    void resetPassword(ResetPasswordRequestDto requestDto);
}
