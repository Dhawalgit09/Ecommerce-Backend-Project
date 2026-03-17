package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.AddProductRequestDto;
import com.example.Ecommerce_DemoProject.dto.AddProductVariationRequestDto;
import com.example.Ecommerce_DemoProject.dto.ProductResponseDto;
import com.example.Ecommerce_DemoProject.dto.ProductVariationResponseDto;
import com.example.Ecommerce_DemoProject.entity.Category;
import com.example.Ecommerce_DemoProject.entity.Product;
import com.example.Ecommerce_DemoProject.entity.ProductVariation;
import com.example.Ecommerce_DemoProject.entity.User;
import com.example.Ecommerce_DemoProject.exception.CategoryNotFoundException;
import com.example.Ecommerce_DemoProject.exception.InvalidRequestException;
import com.example.Ecommerce_DemoProject.exception.UnauthorizedActionException;
import com.example.Ecommerce_DemoProject.repository.CategoryRepository;
import com.example.Ecommerce_DemoProject.repository.ProductRepository;
import com.example.Ecommerce_DemoProject.repository.ProductVariationRepository;
import com.example.Ecommerce_DemoProject.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SellerProductService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final MetadataValidator metadataValidator;
    private final ProductVariationRepository productVariationRepository;

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName(); // usually email/username

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private void imageValidate(String image) {
        if (!(image.endsWith(".jpg") || image.endsWith(".png") || image.endsWith(".jpeg"))) {
            throw new InvalidRequestException("Invalid image format");
        }
    }

    private Map<String, String> parseStoredMetadata(String metadata) {

        Map<String, String> map = new HashMap<>();
        String[] pairs = metadata.split(",");
        metadata = metadata.replaceAll("[{}]", "");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            map.put(keyValue[0], keyValue[1]);
        }

        return map;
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

        emailService.sendProductCreationEmailToAdmin(
                product.getName(),
                product.getSeller().getEmail()
        );

        return response;
    }


    public ProductVariationResponseDto addVariation(AddProductVariationRequestDto dto) {

        User user = getLoggedInUser();
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new InvalidRequestException("Product not found"));

        if (!product.getSeller().getId().equals(user.getId())) {
            throw new UnauthorizedActionException("You are not the owner");
        }

        if (!product.getIsActive()) {
            throw new InvalidRequestException("Product is not active");
        }

        Map<String, String> metadataMap =
                metadataValidator.validate(product, dto.getMetadata());

        String normalizedMetadata = metadataMap.entrySet()
                .stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .sorted()
                .reduce((a, b) -> a + "," + b)
                .orElse("");

        if (productVariationRepository.existsByProductAndMetadata(product, normalizedMetadata)) {
            throw new InvalidRequestException("Variation already exists");
        }

        imageValidate(dto.getPrimaryImageName());

        product.getVariations().forEach(v -> {
            Map<String, String> existing = parseStoredMetadata(v.getMetadata());
            if (!existing.keySet().equals(metadataMap.keySet())) {
                throw new InvalidRequestException("Metadata structure mismatch");
            }
        });

        ProductVariation variation = new ProductVariation();
        variation.setProduct(product);
        variation.setQuantityAvailable(dto.getQuantityAvailable());
        variation.setPrice(dto.getPrice());
        variation.setMetadata(normalizedMetadata);
        variation.setPrimaryImageName(dto.getPrimaryImageName());
        variation.setIsActive(true);

        productVariationRepository.save(variation);

        ProductVariationResponseDto response = new ProductVariationResponseDto();

        response.setId(variation.getId());
        response.setProductId(product.getId());
        response.setPrice(variation.getPrice());
        response.setQuantityAvailable(variation.getQuantityAvailable());
        response.setMetadata(variation.getMetadata());
        response.setPrimaryImageName(variation.getPrimaryImageName());

        return response;

    }
}
