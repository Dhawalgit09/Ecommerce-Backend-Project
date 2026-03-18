package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.CustomerProductViewResponseDto;
import com.example.Ecommerce_DemoProject.dto.ProductVariationResponseDto;
import com.example.Ecommerce_DemoProject.entity.Product;
import com.example.Ecommerce_DemoProject.entity.ProductVariation;
import com.example.Ecommerce_DemoProject.exception.InvalidRequestException;
import com.example.Ecommerce_DemoProject.repository.ProductRepository;
import com.example.Ecommerce_DemoProject.repository.ProductVariationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerProductService {

    private final ProductRepository productRepository;
    private final ProductVariationRepository productVariationRepository;

    private ProductVariationResponseDto mapVariationToDto(ProductVariation v) {

        ProductVariationResponseDto dto = new ProductVariationResponseDto();

        dto.setId(v.getId());
        dto.setProductId(v.getProduct().getId());
        dto.setPrice(v.getPrice());
        dto.setQuantityAvailable(v.getQuantityAvailable());
        dto.setMetadata(v.getMetadata());
        dto.setPrimaryImageName(v.getPrimaryImageName());

        return dto;
    }

    @Transactional(readOnly = true)
    public CustomerProductViewResponseDto viewProduct(UUID productId) {

        if (productId == null) {
            throw new InvalidRequestException("Product ID cannot be null");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new InvalidRequestException("Product not found"));

        if (Boolean.TRUE.equals(product.getIsDeleted())) {
            throw new InvalidRequestException("Product is deleted");
        }

        if (!product.getIsActive()) {
            throw new InvalidRequestException("Product is not active");
        }

        List<ProductVariation> variations =
                productVariationRepository.findByProductAndIsActiveTrue(product);

        if (variations.isEmpty()) {
            throw new InvalidRequestException("No active variations available for this product");
        }

        CustomerProductViewResponseDto response = new CustomerProductViewResponseDto();

        response.setProductId(product.getId());
        response.setName(product.getName());
        response.setBrand(product.getBrand());
        response.setDescription(product.getDescription());

        response.setCategoryName(product.getCategory().getName());

        List<ProductVariationResponseDto> variationDtos = variations.stream()
                .map(this::mapVariationToDto)
                .toList();

        response.setVariations(variationDtos);

        return response;
    }
}


