package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.AddressUpdateRequestDto;
import com.example.Ecommerce_DemoProject.dto.SellerProfileResponseDto;
import com.example.Ecommerce_DemoProject.dto.SellerRegisterRequestDto;
import com.example.Ecommerce_DemoProject.dto.SellerRegisterResponseDto;
import com.example.Ecommerce_DemoProject.dto.UpdatePasswordDto;
import com.example.Ecommerce_DemoProject.dto.UpdateSellerProfileRequestDto;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface SellerService {

    SellerRegisterResponseDto registerSeller(SellerRegisterRequestDto request);

    SellerProfileResponseDto getSellerProfile(String email);

    List<String> updateSellerProfile(
            String email,
            UpdateSellerProfileRequestDto dto,
            MultipartFile image
    );

    void updatePassword(String email, UpdatePasswordDto dto, String accessToken);

    void updateAddress(UUID addressId, AddressUpdateRequestDto dto, Authentication authentication);
}
