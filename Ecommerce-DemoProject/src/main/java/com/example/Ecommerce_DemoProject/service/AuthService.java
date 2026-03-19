package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.ForgotPasswordRequestDto;
import com.example.Ecommerce_DemoProject.dto.LoginRequestDto;
import com.example.Ecommerce_DemoProject.dto.LoginResponseDto;
import com.example.Ecommerce_DemoProject.dto.RefreshTokenRequestDto;
import com.example.Ecommerce_DemoProject.dto.ResetPasswordRequestDto;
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
