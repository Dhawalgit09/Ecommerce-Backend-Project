package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.ApiResponseDto;
import com.example.Ecommerce_DemoProject.dto.SellerProfileResponseDto;
import com.example.Ecommerce_DemoProject.dto.SellerRegisterRequestDto;
import com.example.Ecommerce_DemoProject.dto.SellerRegisterResponseDto;
import com.example.Ecommerce_DemoProject.service.SellerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/seller")
@RequiredArgsConstructor
public class SellerController {

    private final SellerService sellerService;

    @PostMapping("/register")
    public ResponseEntity<SellerRegisterResponseDto> registerSeller(
            @RequestBody @Valid SellerRegisterRequestDto request) {

        SellerRegisterResponseDto response = sellerService.registerSeller(request);

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('SELLER')")
    @GetMapping("/profile")
    public ResponseEntity<SellerProfileResponseDto> viewSellerProfile(
            Authentication authentication
    ) {

        SellerProfileResponseDto response =
                sellerService.getSellerProfile(authentication.getName());

        return ResponseEntity.ok(response);
    }

}
