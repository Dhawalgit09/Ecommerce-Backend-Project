package com.example.Ecommerce_DemoProject.service.impl;

import com.example.Ecommerce_DemoProject.config.CacheConfig;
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
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import com.example.Ecommerce_DemoProject.repository.CategoryRepository;
import com.example.Ecommerce_DemoProject.repository.ProductRepository;
import com.example.Ecommerce_DemoProject.repository.ProductVariationRepository;
import com.example.Ecommerce_DemoProject.repository.UserRepository;
import com.example.Ecommerce_DemoProject.service.EmailService;
import com.example.Ecommerce_DemoProject.service.ImageStorageService;
import com.example.Ecommerce_DemoProject.service.MetadataValidator;
import com.example.Ecommerce_DemoProject.service.SellerProductService;
import org.springframework.cache.annotation.CacheEvict;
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
    private final MessageResolver messageResolver;
    private static final List<String> ALLOWED_SORT_FIELDS =
            List.of("id", "name", "brand");

    public SellerProductServiceImpl(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            EmailService emailService,
            MetadataValidator metadataValidator,
            ProductVariationRepository productVariationRepository,
            ImageStorageService imageStorageService,
            MessageResolver messageResolver
    ) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.metadataValidator = metadataValidator;
        this.productVariationRepository = productVariationRepository;
        this.imageStorageService = imageStorageService;
        this.messageResolver = messageResolver;
    }

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName(); // usually email/username

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidRequestException("exception.user.notFound.simple"));
    }

    private ProductWithCategoryResponseDto mapToDto(Product product) {
        return ProductWithCategoryResponseDto.builder()
                .productId(product.getId())
                .name(product.getName())
                .brand(product.getBrand())
                .isActive(product.getIsActive())
                .categoryName(product.getCategory().getName())
                .build();
    }

    private ProductVariationResponseDto mapVariationToDto(ProductVariation v) {
        return ProductVariationResponseDto.builder()
                .id(v.getId())
                .productId(v.getProduct().getId())
                .price(v.getPrice())
                .quantityAvailable(v.getQuantityAvailable())
                .metadata(metadataValidator.parseStoredMetadata(v.getMetadata()))
                .primaryImageName(
                        imageStorageService.getVariationPrimaryImageUrl(v.getProduct().getId(), v.getId())
                )
                .build();
    }

    @Override
    @Transactional
    public ProductResponseDto addProduct(AddProductRequestDto dto) {

        User seller = getLoggedInUser();
        String normalizedName = dto.getName().trim();
        String normalizedBrand = dto.getBrand().trim();
        String normalizedDescription = dto.getDescription() == null ? null : dto.getDescription().trim();

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() ->
                        new CategoryNotFoundException("exception.category.notFound"));

        boolean isLeaf = !categoryRepository.existsByParentCategory(category);

        if (!isLeaf) {
            throw new InvalidRequestException("exception.product.leafCategory.only");
        }

        boolean productExists = productRepository.existsByNameAndBrandAndCategoryAndSeller(
                normalizedName,
                normalizedBrand,
                category,
                seller
        );

        if (productExists) {
            throw new InvalidRequestException(
                    "exception.product.duplicate.forSeller"
            );
        }

        Product product = new Product();

        product.setName(normalizedName);
        product.setBrand(normalizedBrand);
        product.setDescription(normalizedDescription);
        product.setCategory(category);
        product.setSeller(seller);

        product.setIsActive(false);
        product.setIsCancellable(dto.getIsCancellable() != null ? dto.getIsCancellable() : false);
        product.setIsReturnable(dto.getIsReturnable() != null ? dto.getIsReturnable() : false);

        Product savedProduct = productRepository.save(product);

        emailService.sendProductCreationEmailToAdmin(
                product.getName(),
                product.getSeller().getEmail()
        );

        return ProductResponseDto.builder()
                .productId(savedProduct.getId())
                .name(savedProduct.getName())
                .brand(savedProduct.getBrand())
                .isActive(savedProduct.getIsActive())
                .build();
    }

    @Override
    @CacheEvict(value = CacheConfig.CUSTOMER_PRODUCT_VIEW_CACHE, key = "#dto.productId")
    @Transactional
    public ProductVariationResponseDto addVariation(
            AddProductVariationRequestDto dto,
            MultipartFile primaryImage,
            List<MultipartFile> secondaryImages
    ) {

        User user = getLoggedInUser();
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new InvalidRequestException("exception.product.notFound"));

        if (!product.getSeller().getId().equals(user.getId())) {
            throw new UnauthorizedActionException("exception.product.owner.required");
        }

        if (!product.getIsActive()) {
            throw new InvalidRequestException("exception.product.notActive");
        }

        Map<String, String> metadataMap =
                metadataValidator.validate(product, dto.getMetadata());

        String normalizedMetadata = metadataValidator.normalizeMetadata(metadataMap);

        imageStorageService.validateImage(primaryImage);

        List<ProductVariation> existingVariations = productVariationRepository.findByProduct(product);

        existingVariations.forEach(v -> {
            Map<String, String> existing = metadataValidator.parseStoredMetadata(v.getMetadata());

            if (metadataValidator.normalizeMetadata(existing).equals(normalizedMetadata)) {
                throw new InvalidRequestException("exception.variation.exists");
            }

            if (!existing.keySet().equals(metadataMap.keySet())) {
                throw new InvalidRequestException("exception.metadata.structure.mismatch");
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

        return ProductVariationResponseDto.builder()
                .id(savedVariation.getId())
                .productId(product.getId())
                .price(savedVariation.getPrice())
                .quantityAvailable(savedVariation.getQuantityAvailable())
                .metadata(metadataValidator.parseStoredMetadata(savedVariation.getMetadata()))
                .primaryImageName(
                        imageStorageService.getVariationPrimaryImageUrl(product.getId(), savedVariation.getId())
                )
                .build();

    }


    @Override
    @Transactional(readOnly = true)
    public Page<ProductWithCategoryResponseDto> getAllSellerProducts(int max, int offset, String sort,
                                                         String order, String query, UUID productId
    ) {

        User seller = getLoggedInUser();

        if (max <= 0 || max > 50) {
            throw new InvalidRequestException("exception.pagination.max.range");
        }

        if (offset < 0) {
            throw new InvalidRequestException("exception.pagination.offset.negative");
        }

        String normalizedSort = sort == null ? null : sort.trim();
        String normalizedOrder = order == null ? null : order.trim();

        if (normalizedSort == null || normalizedSort.isBlank() || !ALLOWED_SORT_FIELDS.contains(normalizedSort)) {
            throw new InvalidRequestException("exception.sort.invalid");
        }

        Sort.Direction direction;

        if (normalizedOrder == null || normalizedOrder.isBlank()) {
            throw new InvalidRequestException("exception.order.invalid");
        }

        if (normalizedOrder.equalsIgnoreCase("desc")) {
            direction = Sort.Direction.DESC;
        } else if (normalizedOrder.equalsIgnoreCase("asc")) {
            direction = Sort.Direction.ASC;
        } else {
            throw new InvalidRequestException("exception.order.invalid");
        }

        Pageable pageable = PageRequest.of(offset, max, Sort.by(direction, normalizedSort));

        Page<Product> productPage;

        if (productId != null) {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new InvalidRequestException("exception.product.notFound"));

            if (!product.getSeller().getId().equals(seller.getId())) {
                throw new UnauthorizedActionException("exception.action.notAllowed");
            }

            if (product.getIsDeleted()) {
                throw new InvalidRequestException("exception.product.deleted");
            }

            return new PageImpl<>(
                    List.of(mapToDto(product)),
                    pageable,
                    1
            );
        }

        String normalizedQuery = query == null ? null : query.trim();

        if (normalizedQuery != null && !normalizedQuery.isBlank()) {
            productPage = productRepository.searchSellerProducts(seller, normalizedQuery, pageable);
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
            throw new InvalidRequestException("exception.pagination.max.range");
        }

        if (offset < 0) {
            throw new InvalidRequestException("exception.pagination.offset.negative");
        }

        List<String> allowedSortFields = List.of("id", "price", "quantityAvailable");

        String normalizedSort = sort == null ? null : sort.trim();
        String normalizedOrder = order == null ? null : order.trim();

        if (normalizedSort == null || normalizedSort.isBlank() || !allowedSortFields.contains(normalizedSort)) {
            throw new InvalidRequestException("exception.sort.invalid");
        }

        Sort.Direction direction;

        if (normalizedOrder == null || normalizedOrder.isBlank()) {
            throw new InvalidRequestException("exception.order.invalid");
        }

        if (normalizedOrder.equalsIgnoreCase("desc")) {
            direction = Sort.Direction.DESC;
        } else if (normalizedOrder.equalsIgnoreCase("asc")) {
            direction = Sort.Direction.ASC;
        } else {
            throw new InvalidRequestException("exception.order.invalid");
        }

        Pageable pageable = PageRequest.of(offset, max, Sort.by(direction, normalizedSort));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new InvalidRequestException("exception.product.notFound"));

        if (!product.getSeller().getId().equals(seller.getId())) {
            throw new UnauthorizedActionException("exception.product.view.unauthorized");
        }

        if (Boolean.TRUE.equals(product.getIsDeleted())) {
            throw new InvalidRequestException("exception.product.deleted");
        }

        if (variationId != null) {

            ProductVariation variation = productVariationRepository.findById(variationId)
                    .orElseThrow(() -> new InvalidRequestException("exception.variation.notFound"));

            if (!variation.getProduct().getId().equals(productId)) {
                throw new InvalidRequestException("exception.variation.productMismatch");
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
    @CacheEvict(value = CacheConfig.CUSTOMER_PRODUCT_VIEW_CACHE, key = "#productId")
    @Transactional
    public void deleteProduct(UUID productId) {

        User seller = getLoggedInUser();
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new InvalidRequestException("exception.product.notFound"));

        if (!product.getSeller().getId().equals(seller.getId())) {
            throw new UnauthorizedActionException("exception.product.delete.unauthorized");
        }

        if (Boolean.TRUE.equals(product.getIsDeleted())) {
            throw new InvalidRequestException("exception.product.alreadyDeleted");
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
    @CacheEvict(value = CacheConfig.CUSTOMER_PRODUCT_VIEW_CACHE, key = "#productId")
    @Transactional
    public ProductResponseDto updateProduct(UUID productId, UpdateProductRequestDto dto) {

        User seller = getLoggedInUser();
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new InvalidRequestException("exception.product.notFound"));

        if (!product.getSeller().getId().equals(seller.getId())) {
            throw new UnauthorizedActionException("exception.product.update.unauthorized");
        }

        if (Boolean.TRUE.equals(product.getIsDeleted())) {
            throw new InvalidRequestException("exception.product.deleted");
        }

        if (dto.getName() != null && !dto.getName().trim().equals(product.getName())) {
            String normalizedName = dto.getName().trim();

            boolean exists = productRepository.existsByNameAndBrandAndCategoryAndSeller(
                    normalizedName,
                    product.getBrand(),
                    product.getCategory(),
                    seller
            );

            if (exists) {
                throw new InvalidRequestException(
                        "exception.product.duplicate"
                );
            }

            product.setName(normalizedName);
        }

        if (dto.getDescription() != null) {
            product.setDescription(dto.getDescription().trim());
        }

        if (dto.getIsCancellable() != null) {
            product.setIsCancellable(dto.getIsCancellable());
        }

        if (dto.getIsReturnable() != null) {
            product.setIsReturnable(dto.getIsReturnable());
        }

        Product updatedProduct = productRepository.save(product);

        return ProductResponseDto.builder()
                .productId(updatedProduct.getId())
                .name(updatedProduct.getName())
                .brand(updatedProduct.getBrand())
                .isActive(updatedProduct.getIsActive())
                .build();
    }

    @Override
    @CacheEvict(value = CacheConfig.CUSTOMER_PRODUCT_VIEW_CACHE, key = "#result.productId")
    @Transactional
    public ProductVariationResponseDto updateProductVariation(
            UUID variationId,
            UpdateProductVariationRequestDto dto,
            MultipartFile primaryImage,
            List<MultipartFile> secondaryImages
    ) {

        User seller = getLoggedInUser();

        ProductVariation variation = productVariationRepository.findById(variationId)
                .orElseThrow(() -> new InvalidRequestException("exception.variation.notFound"));

        Product product = variation.getProduct();

        if (!product.getSeller().getId().equals(seller.getId())) {
            throw new UnauthorizedActionException("exception.variation.update.unauthorized");
        }

        if (Boolean.TRUE.equals(product.getIsDeleted())) {
            throw new InvalidRequestException("exception.product.deleted");
        }

        if (!product.getIsActive()) {
            throw new InvalidRequestException("exception.product.notActive");
        }

        if (dto.getMetadata() != null) {

            Map<String, String> metadataMap =
                    metadataValidator.validate(product, dto.getMetadata());

            String normalizedMetadata = metadataValidator.normalizeMetadata(metadataMap);

            productVariationRepository.findByProduct(product).forEach(v -> {
                if (!v.getId().equals(variationId)) {
                    Map<String, String> existing = metadataValidator.parseStoredMetadata(v.getMetadata());

                    if (metadataValidator.normalizeMetadata(existing).equals(normalizedMetadata)) {
                        throw new InvalidRequestException("exception.variation.duplicate");
                    }

                    if (!existing.keySet().equals(metadataMap.keySet())) {
                        throw new InvalidRequestException("exception.metadata.structure.mismatch");
                    }
                }
            });

            variation.setMetadata(normalizedMetadata);
        }

        if (dto.getPrice() != null) {
            if (dto.getPrice() <= 0) {
                throw new InvalidRequestException("exception.price.positive");
            }
            variation.setPrice(dto.getPrice());
        }

        if (dto.getQuantityAvailable() != null) {
            if (dto.getQuantityAvailable() < 0) {
                throw new InvalidRequestException("exception.quantity.negative");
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
