package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.product.CustomerProductListResponseDto;

import java.util.List;
import java.util.UUID;

public interface AdminProductService {

    List<CustomerProductListResponseDto> viewAllProducts(
            int max,
            int offset,
            String sort,
            String order,
            UUID categoryId,
            UUID productId,
            UUID sellerId
    );

    void activateDeactivateProduct(UUID productId, boolean active);
}
