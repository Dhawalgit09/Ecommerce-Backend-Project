package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.SellerRegisterRequestDto;
import com.example.Ecommerce_DemoProject.dto.SellerRegisterResponseDto;
import com.example.Ecommerce_DemoProject.service.SellerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}
