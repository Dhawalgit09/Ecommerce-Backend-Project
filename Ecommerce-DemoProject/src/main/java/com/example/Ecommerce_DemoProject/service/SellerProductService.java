package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.AddProductRequestDto;
import com.example.Ecommerce_DemoProject.dto.ProductResponseDto;
import com.example.Ecommerce_DemoProject.entity.Category;
import com.example.Ecommerce_DemoProject.entity.Product;
import com.example.Ecommerce_DemoProject.entity.User;
import com.example.Ecommerce_DemoProject.exception.CategoryNotFoundException;
import com.example.Ecommerce_DemoProject.exception.InvalidRequestException;
import com.example.Ecommerce_DemoProject.repository.CategoryRepository;
import com.example.Ecommerce_DemoProject.repository.ProductRepository;
import com.example.Ecommerce_DemoProject.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SellerProductService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName(); // usually email/username

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public ProductResponseDto addProduct(AddProductRequestDto dto) {

        User seller = getLoggedInUser();

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() ->
                        new CategoryNotFoundException("Category does not exist"));

        boolean isLeaf = !categoryRepository.existsByParentCategory(category);

        if (!isLeaf) {
            throw new InvalidRequestException("Product can only be added to leaf category");
        }

        boolean productExists = productRepository.existsByNameAndBrandAndCategoryAndSeller(
                dto.getName(),
                dto.getBrand(),
                category,
                seller
        );

        if (productExists) {
            throw new InvalidRequestException(
                    "Product already exists with same name, brand and category for this seller"
            );
        }

        Product product = new Product();

        product.setName(dto.getName());
        product.setBrand(dto.getBrand());
        product.setDescription(dto.getDescription());
        product.setCategory(category);
        product.setSeller(seller);

        product.setIsActive(false);
        product.setIsCancellable(dto.getIsCancellable() != null ? dto.getIsCancellable() : false);
        product.setIsReturnable(dto.getIsReturnable() != null ? dto.getIsReturnable() : false);

        Product savedProduct = productRepository.save(product);

        ProductResponseDto response = new ProductResponseDto();

        response.setProductId(savedProduct.getId());
        response.setName(savedProduct.getName());
        response.setBrand(savedProduct.getBrand());
        response.setIsActive(savedProduct.getIsActive());

        return response;
    }
}
