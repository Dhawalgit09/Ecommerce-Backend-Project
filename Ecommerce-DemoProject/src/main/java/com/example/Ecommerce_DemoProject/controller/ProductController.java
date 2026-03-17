package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.*;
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

    @PostMapping("/seller/add-variation")
    public ResponseEntity<ApiDataResponseDto> addVariation(
            @Valid @RequestBody AddProductVariationRequestDto dto) {

        ProductVariationResponseDto response = sellerProductService.addVariation(dto);

        return ResponseEntity.ok(
                new ApiDataResponseDto("Product Variation Added Successfully",response,200,LocalDateTime.now()));
    }
}
