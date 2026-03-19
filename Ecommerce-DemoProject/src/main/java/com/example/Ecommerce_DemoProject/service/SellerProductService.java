package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.product.AddProductRequestDto;
import com.example.Ecommerce_DemoProject.dto.product.AddProductVariationRequestDto;
import com.example.Ecommerce_DemoProject.dto.product.ProductResponseDto;
import com.example.Ecommerce_DemoProject.dto.product.ProductVariationResponseDto;
import com.example.Ecommerce_DemoProject.dto.product.ProductWithCategoryResponseDto;
import com.example.Ecommerce_DemoProject.dto.product.UpdateProductRequestDto;
import com.example.Ecommerce_DemoProject.dto.product.UpdateProductVariationRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface SellerProductService {

    ProductResponseDto addProduct(AddProductRequestDto dto);

    ProductVariationResponseDto addVariation(
            AddProductVariationRequestDto dto,
            MultipartFile primaryImage,
            List<MultipartFile> secondaryImages
    );

    Page<ProductWithCategoryResponseDto> getAllSellerProducts(
            int max,
            int offset,
            String sort,
            String order,
            String query,
            UUID productId
    );

    Page<ProductVariationResponseDto> getAllProductVariations(
            int max,
            int offset,
            String sort,
            String order,
            UUID productId,
            UUID variationId
    );

    void deleteProduct(UUID productId);

    ProductResponseDto updateProduct(UUID productId, UpdateProductRequestDto dto);

    ProductVariationResponseDto updateProductVariation(
            UUID variationId,
            UpdateProductVariationRequestDto dto,
            MultipartFile primaryImage,
            List<MultipartFile> secondaryImages
    );
}
