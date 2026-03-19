package com.example.Ecommerce_DemoProject.service.impl;

import com.example.Ecommerce_DemoProject.dto.product.AddProductRequestDto;
import com.example.Ecommerce_DemoProject.dto.product.AddProductVariationRequestDto;
import com.example.Ecommerce_DemoProject.dto.product.ProductResponseDto;
import com.example.Ecommerce_DemoProject.dto.product.ProductVariationResponseDto;
import com.example.Ecommerce_DemoProject.dto.product.ProductWithCategoryResponseDto;
import com.example.Ecommerce_DemoProject.dto.product.UpdateProductRequestDto;
import com.example.Ecommerce_DemoProject.dto.product.UpdateProductVariationRequestDto;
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
import com.example.Ecommerce_DemoProject.service.EmailService;
import com.example.Ecommerce_DemoProject.service.ImageStorageService;
import com.example.Ecommerce_DemoProject.service.MetadataValidator;
import com.example.Ecommerce_DemoProject.service.SellerProductService;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class SellerProductServiceImpl implements SellerProductService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final MetadataValidator metadataValidator;
    private final ProductVariationRepository productVariationRepository;
    private final ImageStorageService imageStorageService;
    private static final List<String> ALLOWED_SORT_FIELDS =
            List.of("id", "name", "brand");

    public SellerProductServiceImpl(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            EmailService emailService,
            MetadataValidator metadataValidator,
            ProductVariationRepository productVariationRepository,
            ImageStorageService imageStorageService
    ) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.metadataValidator = metadataValidator;
        this.productVariationRepository = productVariationRepository;
        this.imageStorageService = imageStorageService;
    }

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName(); // usually email/username

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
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
        dto.setMetadata(metadataValidator.parseStoredMetadata(v.getMetadata()));
        dto.setPrimaryImageName(
                imageStorageService.getVariationPrimaryImageUrl(v.getProduct().getId(), v.getId())
        );

        return dto;
    }

    @Override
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

    @Override
    @Transactional
    public ProductVariationResponseDto addVariation(
            AddProductVariationRequestDto dto,
            MultipartFile primaryImage,
            List<MultipartFile> secondaryImages
    ) {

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

        String normalizedMetadata = metadataValidator.normalizeMetadata(metadataMap);

        imageStorageService.validateImage(primaryImage);

        List<ProductVariation> existingVariations = productVariationRepository.findByProduct(product);

        existingVariations.forEach(v -> {
            Map<String, String> existing = metadataValidator.parseStoredMetadata(v.getMetadata());

            if (metadataValidator.normalizeMetadata(existing).equals(normalizedMetadata)) {
                throw new InvalidRequestException("Variation already exists");
            }

            if (!existing.keySet().equals(metadataMap.keySet())) {
                throw new InvalidRequestException("Metadata structure mismatch");
            }
        });

        ProductVariation variation = new ProductVariation();
        variation.setProduct(product);
        variation.setQuantityAvailable(dto.getQuantityAvailable());
        variation.setPrice(dto.getPrice());
        variation.setMetadata(normalizedMetadata);
        variation.setIsActive(true);

        ProductVariation savedVariation = productVariationRepository.save(variation);

        imageStorageService.saveVariationPrimaryImage(
                product.getId(),
                savedVariation.getId(),
                primaryImage
        );

        if (secondaryImages != null) {
            imageStorageService.replaceVariationSecondaryImages(
                    product.getId(),
                    savedVariation.getId(),
                    secondaryImages
            );
        }

        ProductVariationResponseDto response = new ProductVariationResponseDto();

        response.setId(savedVariation.getId());
        response.setProductId(product.getId());
        response.setPrice(savedVariation.getPrice());
        response.setQuantityAvailable(savedVariation.getQuantityAvailable());
        response.setMetadata(metadataValidator.parseStoredMetadata(savedVariation.getMetadata()));
        response.setPrimaryImageName(
                imageStorageService.getVariationPrimaryImageUrl(product.getId(), savedVariation.getId())
        );

        return response;

    }


    @Override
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


    @Override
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

    @Override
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

    @Override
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

    @Override
    @Transactional
    public ProductVariationResponseDto updateProductVariation(
            UUID variationId,
            UpdateProductVariationRequestDto dto,
            MultipartFile primaryImage,
            List<MultipartFile> secondaryImages
    ) {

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

            String normalizedMetadata = metadataValidator.normalizeMetadata(metadataMap);

            productVariationRepository.findByProduct(product).forEach(v -> {
                if (!v.getId().equals(variationId)) {
                    Map<String, String> existing = metadataValidator.parseStoredMetadata(v.getMetadata());

                    if (metadataValidator.normalizeMetadata(existing).equals(normalizedMetadata)) {
                        throw new InvalidRequestException("Another variation already exists with same metadata");
                    }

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

        if (primaryImage != null && !primaryImage.isEmpty()) {
            imageStorageService.validateImage(primaryImage);
            imageStorageService.saveVariationPrimaryImage(
                    product.getId(),
                    variation.getId(),
                    primaryImage
            );
        }

        if (secondaryImages != null) {
            imageStorageService.replaceVariationSecondaryImages(
                    product.getId(),
                    variation.getId(),
                    secondaryImages
            );
        }

        if (dto.getIsActive() != null) {
            variation.setIsActive(dto.getIsActive());
        }

        ProductVariation updated = productVariationRepository.save(variation);

        return mapVariationToDto(updated);
    }
}
