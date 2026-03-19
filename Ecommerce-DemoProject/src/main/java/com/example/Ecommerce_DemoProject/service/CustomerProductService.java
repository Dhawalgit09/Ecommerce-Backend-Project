package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.product.CustomerProductListResponseDto;
import com.example.Ecommerce_DemoProject.dto.product.CustomerProductViewResponseDto;

import java.util.List;
import java.util.UUID;

public interface CustomerProductService {

    CustomerProductViewResponseDto viewProduct(UUID productId);

    List<CustomerProductListResponseDto> viewAllProducts(
            int max,
            int offset,
            String sort,
            String order,
            UUID categoryId
    );

    List<CustomerProductListResponseDto> viewSimilarProducts(
            UUID productId,
            int max,
            int offset,
            String sort,
            String order
    );
}
