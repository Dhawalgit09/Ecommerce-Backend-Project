package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.AddProductRequestDto;
import com.example.Ecommerce_DemoProject.dto.ApiDataResponseDto;
import com.example.Ecommerce_DemoProject.dto.ProductResponseDto;
import com.example.Ecommerce_DemoProject.service.SellerProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final SellerProductService sellerProductService;

    @PreAuthorize("hasRole('SELLER')")
    @PostMapping("/seller/add-product")
    public ResponseEntity<ApiDataResponseDto> addProduct(
            @Valid @RequestBody AddProductRequestDto dto) {

        ProductResponseDto response = sellerProductService.addProduct(dto);
        return ResponseEntity.ok(
                new ApiDataResponseDto(
                        "Product Added successfully",response,200, LocalDateTime.now()));
    }
}
