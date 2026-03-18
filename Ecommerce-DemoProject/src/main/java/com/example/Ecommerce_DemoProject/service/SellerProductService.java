package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.*;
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
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SellerProductService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final MetadataValidator metadataValidator;
    private final ProductVariationRepository productVariationRepository;
    private static final List<String> ALLOWED_SORT_FIELDS =
            List.of("id", "name", "brand");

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

    private ProductWithCategoryResponseDto mapToDto(Product product) {

        ProductWithCategoryResponseDto dto = new ProductWithCategoryResponseDto();

        dto.setProductId(product.getId());
        dto.setName(product.getName());
        dto.setBrand(product.getBrand());
        dto.setIsActive(product.getIsActive());

        dto.setCategoryName(product.getCategory().getName());

        return dto;
    }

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

    @Transactional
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

    @Transactional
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


    @Transactional(readOnly = true)
    public Page<ProductWithCategoryResponseDto> getAllSellerProducts(int max, int offset, String sort,
                                                         String order, String query, UUID productId
    ) {

        User seller = getLoggedInUser();

        if (max <= 0 || max > 50) {
            throw new InvalidRequestException("Max must be between 1 and 50");
        }

        if (offset < 0) {
            throw new InvalidRequestException("Offset cannot be negative");
        }

        if (!ALLOWED_SORT_FIELDS.contains(sort)) {
            throw new InvalidRequestException("Invalid sort field");
        }

        Sort.Direction direction =
                order.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(offset, max, Sort.by(direction, sort));

        Page<Product> productPage;

        if (productId != null) {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new InvalidRequestException("Product not found"));

            if (!product.getSeller().getId().equals(seller.getId())) {
                throw new UnauthorizedActionException("You are not allowed");
            }

            if (product.getIsDeleted()) {
                throw new InvalidRequestException("Product is deleted");
            }

            return new PageImpl<>(
                    List.of(mapToDto(product)),
                    pageable,
                    1
            );
        }

        if (query != null && !query.isBlank()) {
            productPage = productRepository.searchSellerProducts(seller, query, pageable);
        } else {
            productPage = productRepository.findBySellerAndIsDeletedFalse(seller, pageable);
        }

        return productPage.map(this::mapToDto);
    }


    @Transactional(readOnly = true)
    public Page<ProductVariationResponseDto> getAllProductVariations(int max, int offset, String sort,
                                                                     String order, UUID productId, UUID variationId
    ) {

        User seller = getLoggedInUser();

        if (max <= 0 || max > 50) {
            throw new InvalidRequestException("Max must be between 1 and 50");
        }

        if (offset < 0) {
            throw new InvalidRequestException("Offset cannot be negative");
        }

        List<String> allowedSortFields = List.of("id", "price", "quantityAvailable");

        if (!allowedSortFields.contains(sort)) {
            throw new InvalidRequestException("Invalid sort field");
        }

        Sort.Direction direction =
                order.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(offset, max, Sort.by(direction, sort));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new InvalidRequestException("Product not found"));

        if (!product.getSeller().getId().equals(seller.getId())) {
            throw new UnauthorizedActionException("You are not allowed to view this product");
        }

        if (Boolean.TRUE.equals(product.getIsDeleted())) {
            throw new InvalidRequestException("Product is deleted");
        }

        if (variationId != null) {

            ProductVariation variation = productVariationRepository.findById(variationId)
                    .orElseThrow(() -> new InvalidRequestException("Variation not found"));

            if (!variation.getProduct().getId().equals(productId)) {
                throw new InvalidRequestException("Variation does not belong to this product");
            }

            return new PageImpl<>(
                    List.of(mapVariationToDto(variation)),
                    pageable,
                    1
            );
        }

        Page<ProductVariation> variationPage =
                productVariationRepository.findByProduct(product, pageable);

        return variationPage.map(this::mapVariationToDto);
    }

    @Transactional
    public void deleteProduct(UUID productId) {

        User seller = getLoggedInUser();
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new InvalidRequestException("Product not found"));

        if (!product.getSeller().getId().equals(seller.getId())) {
            throw new UnauthorizedActionException("You are not allowed to delete this product");
        }

        if (Boolean.TRUE.equals(product.getIsDeleted())) {
            throw new InvalidRequestException("Product is already deleted");
        }

        product.getVariations().forEach(variation -> {
            variation.setIsDeleted(true);
            variation.setIsActive(false);
        });

        product.setIsDeleted(true);
        product.setIsActive(false);

        productRepository.save(product);
    }

    @Transactional
    public ProductResponseDto updateProduct(UUID productId, UpdateProductRequestDto dto) {

        User seller = getLoggedInUser();
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new InvalidRequestException("Product not found"));

        if (!product.getSeller().getId().equals(seller.getId())) {
            throw new UnauthorizedActionException("You are not allowed to update this product");
        }

        if (Boolean.TRUE.equals(product.getIsDeleted())) {
            throw new InvalidRequestException("Product is deleted");
        }

        if (dto.getName() != null && !dto.getName().equals(product.getName())) {

            boolean exists = productRepository.existsByNameAndBrandAndCategoryAndSeller(
                    dto.getName(),
                    product.getBrand(),
                    product.getCategory(),
                    seller
            );

            if (exists) {
                throw new InvalidRequestException(
                        "Product already exists with same name, brand and category");
            }

            product.setName(dto.getName());
        }

        if (dto.getDescription() != null) {
            product.setDescription(dto.getDescription());
        }

        if (dto.getIsCancellable() != null) {
            product.setIsCancellable(dto.getIsCancellable());
        }

        if (dto.getIsReturnable() != null) {
            product.setIsReturnable(dto.getIsReturnable());
        }

        Product updatedProduct = productRepository.save(product);

        ProductResponseDto response = new ProductResponseDto();
        response.setProductId(updatedProduct.getId());
        response.setName(updatedProduct.getName());
        response.setBrand(updatedProduct.getBrand());
        response.setIsActive(updatedProduct.getIsActive());

        return response;
    }

    @Transactional
    public ProductVariationResponseDto updateProductVariation(UUID variationId,
                                                              UpdateProductVariationRequestDto dto) {

        User seller = getLoggedInUser();

        ProductVariation variation = productVariationRepository.findById(variationId)
                .orElseThrow(() -> new InvalidRequestException("Variation not found"));

        Product product = variation.getProduct();

        if (!product.getSeller().getId().equals(seller.getId())) {
            throw new UnauthorizedActionException("You are not allowed to update this variation");
        }

        if (Boolean.TRUE.equals(product.getIsDeleted())) {
            throw new InvalidRequestException("Product is deleted");
        }

        if (!product.getIsActive()) {
            throw new InvalidRequestException("Product is not active");
        }

        if (dto.getMetadata() != null) {

            Map<String, String> metadataMap =
                    metadataValidator.validate(product, dto.getMetadata());

            String normalizedMetadata = metadataMap.entrySet()
                    .stream()
                    .map(e -> e.getKey() + "=" + e.getValue())
                    .sorted()
                    .reduce((a, b) -> a + "," + b)
                    .orElse("");

            boolean exists = productVariationRepository
                    .existsByProductAndMetadataAndIdNot(product, normalizedMetadata, variationId);

            if (exists) {
                throw new InvalidRequestException("Another variation already exists with same metadata");
            }

            product.getVariations().forEach(v -> {
                if (!v.getId().equals(variationId)) {
                    Map<String, String> existing = parseStoredMetadata(v.getMetadata());
                    if (!existing.keySet().equals(metadataMap.keySet())) {
                        throw new InvalidRequestException("Metadata structure mismatch");
                    }
                }
            });

            variation.setMetadata(normalizedMetadata);
        }

        if (dto.getPrice() != null) {
            if (dto.getPrice() <= 0) {
                throw new InvalidRequestException("Price must be greater than 0");
            }
            variation.setPrice(dto.getPrice());
        }

        if (dto.getQuantityAvailable() != null) {
            if (dto.getQuantityAvailable() < 0) {
                throw new InvalidRequestException("Quantity cannot be negative");
            }
            variation.setQuantityAvailable(dto.getQuantityAvailable());
        }

        if (dto.getPrimaryImageName() != null) {
            imageValidate(dto.getPrimaryImageName());
            variation.setPrimaryImageName(dto.getPrimaryImageName());
        }

        if (dto.getSecondaryImages() != null) {
            variation.setSecondaryImages(dto.getSecondaryImages());
        }

        if (dto.getIsActive() != null) {
            variation.setIsActive(dto.getIsActive());
        }

        ProductVariation updated = productVariationRepository.save(variation);

        return mapVariationToDto(updated);
    }
}
