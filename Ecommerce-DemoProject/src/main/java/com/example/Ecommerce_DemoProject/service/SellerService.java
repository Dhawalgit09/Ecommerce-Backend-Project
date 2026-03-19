package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.address.AddressUpdateRequestDto;
import com.example.Ecommerce_DemoProject.dto.seller.SellerProfileResponseDto;
import com.example.Ecommerce_DemoProject.dto.seller.SellerRegisterRequestDto;
import com.example.Ecommerce_DemoProject.dto.seller.SellerRegisterResponseDto;
import com.example.Ecommerce_DemoProject.dto.auth.UpdatePasswordDto;
import com.example.Ecommerce_DemoProject.dto.seller.UpdateSellerProfileRequestDto;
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
