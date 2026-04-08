package com.example.Ecommerce_DemoProject.service.impl;

import com.example.Ecommerce_DemoProject.config.CacheConfig;
import com.example.Ecommerce_DemoProject.dto.product.CustomerProductListResponseDto;
import com.example.Ecommerce_DemoProject.dto.product.CustomerProductViewResponseDto;
import com.example.Ecommerce_DemoProject.dto.product.ProductVariationResponseDto;
import com.example.Ecommerce_DemoProject.entity.Category;
import com.example.Ecommerce_DemoProject.entity.Product;
import com.example.Ecommerce_DemoProject.entity.ProductVariation;
import com.example.Ecommerce_DemoProject.exception.InvalidRequestException;
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import com.example.Ecommerce_DemoProject.repository.CategoryRepository;
import com.example.Ecommerce_DemoProject.repository.ProductRepository;
import com.example.Ecommerce_DemoProject.repository.ProductVariationRepository;
import com.example.Ecommerce_DemoProject.service.CustomerProductService;
import com.example.Ecommerce_DemoProject.service.ImageStorageService;
import com.example.Ecommerce_DemoProject.service.MetadataValidator;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class CustomerProductServiceImpl implements CustomerProductService {

    private final ProductRepository productRepository;
    private final ProductVariationRepository productVariationRepository;
    private final CategoryRepository categoryRepository;
    private final MetadataValidator metadataValidator;
    private final ImageStorageService imageStorageService;
    private final MessageResolver messageResolver;

    public CustomerProductServiceImpl(
            ProductRepository productRepository,
            ProductVariationRepository productVariationRepository,
            CategoryRepository categoryRepository,
            MetadataValidator metadataValidator,
            ImageStorageService imageStorageService,
            MessageResolver messageResolver
    ) {
        this.productRepository = productRepository;
        this.productVariationRepository = productVariationRepository;
        this.categoryRepository = categoryRepository;
        this.metadataValidator = metadataValidator;
        this.imageStorageService = imageStorageService;
        this.messageResolver = messageResolver;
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

    private List<Category> getLeafCategories(Category category) {

        if (category.getChildren() == null || category.getChildren().isEmpty()) {
            return List.of(category);
        }

        List<Category> result = new ArrayList<>();

        for (Category child : category.getChildren()) {
            result.addAll(getLeafCategories(child));
        }

        return result;
    }

    @Override
    @Cacheable(
            value = CacheConfig.CUSTOMER_PRODUCT_VIEW_CACHE,
            key = "#productId",
            unless = "#result == null"
    )
    @Transactional(readOnly = true)
    public CustomerProductViewResponseDto viewProduct(UUID productId) {

        if (productId == null) {
            throw new InvalidRequestException("exception.product.id.null");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new InvalidRequestException("exception.product.notFound"));

        if (Boolean.TRUE.equals(product.getIsDeleted())) {
            throw new InvalidRequestException("exception.product.deleted");
        }

        if (!product.getIsActive()) {
            throw new InvalidRequestException("exception.product.notActive");
        }

        List<ProductVariation> variations =
                productVariationRepository.findByProductAndIsActiveTrue(product);

        if (variations.isEmpty()) {
            throw new InvalidRequestException("exception.product.variation.noneActive");
        }

        List<ProductVariationResponseDto> variationDtos = variations.stream()
                .map(this::mapVariationToDto)
                .toList();
        return CustomerProductViewResponseDto.builder()
                .productId(product.getId())
                .name(product.getName())
                .brand(product.getBrand())
                .description(product.getDescription())
                .categoryName(product.getCategory().getName())
                .variations(variationDtos)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerProductListResponseDto> viewAllProducts(
            int max,
            int offset,
            String sort,
            String order,
            UUID categoryId
    ) {

        String normalizedSort = sort == null ? null : sort.trim();
        String normalizedOrder = order == null ? null : order.trim();

        if (max <= 0 || max > 50) {
            throw new InvalidRequestException(
                    max > 50 ? "exception.pagination.max.range" : "exception.pagination.max.positive"
            );
        }

        if (offset < 0) {
            throw new InvalidRequestException("exception.pagination.offset.negative");
        }

        List<String> allowedSortFields = List.of("id", "name", "brand");

        if (normalizedSort == null || normalizedSort.isBlank()) {
            normalizedSort = "id";
        }

        if (!allowedSortFields.contains(normalizedSort)) {
            throw new InvalidRequestException(
                    messageResolver.getMessage("exception.sort.invalid.field", normalizedSort)
            );
        }

        if (normalizedOrder == null ||
                (!normalizedOrder.equalsIgnoreCase("asc") && !normalizedOrder.equalsIgnoreCase("desc"))) {
            throw new InvalidRequestException("exception.order.invalid.quoted");
        }

        Sort.Direction direction =
                normalizedOrder.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(offset, max, Sort.by(direction, normalizedSort));

        Page<Product> productPage;

        if (categoryId != null) {

            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new InvalidRequestException("exception.category.notFound"));

            List<Category> leafCategories = getLeafCategories(category);

            List<UUID> categoryIds = leafCategories.stream()
                    .map(Category::getId)
                    .toList();

            productPage = productRepository
                    .findByCategoryIdInAndIsActiveTrueAndIsDeletedFalse(categoryIds, pageable);

        } else {

            productPage = productRepository
                    .findByIsActiveTrueAndIsDeletedFalse(pageable);
        }
        return productPage.getContent().stream()
                .map(product -> {

                    List<ProductVariation> variations =
                            productVariationRepository.findByProductAndIsActiveTrue(product);

                    if (variations.isEmpty()) {
                        return null;
                    }

                    return CustomerProductListResponseDto.builder()
                            .productId(product.getId())
                            .name(product.getName())
                            .brand(product.getBrand())
                            .categoryName(product.getCategory().getName())
                            .variations(variations.stream().map(this::mapVariationToDto).toList())
                            .build();
                })
                .filter(Objects::nonNull)
                .toList();
    }


    @Override
    @Transactional(readOnly = true)
    public List<CustomerProductListResponseDto> viewSimilarProducts(
            UUID productId,
            int max,
            int offset,
            String sort,
            String order
    ) {

        String normalizedSort = sort == null ? null : sort.trim();
        String normalizedOrder = order == null ? null : order.trim();

        if (productId == null) {
            throw new InvalidRequestException("exception.product.id.null");
        }

        if (max <= 0 || max > 50) {
            throw new InvalidRequestException(
                    max > 50 ? "exception.pagination.max.range" : "exception.pagination.max.positive"
            );
        }

        if (offset < 0) {
            throw new InvalidRequestException("exception.pagination.offset.negative");
        }

        if (normalizedSort == null || normalizedSort.isBlank()) {
            normalizedSort = "id";
        }

        List<String> allowedSortFields = List.of("id", "name", "brand");

        if (!allowedSortFields.contains(normalizedSort)) {
            throw new InvalidRequestException(
                    messageResolver.getMessage("exception.sort.invalid.field", normalizedSort)
            );
        }

        if (normalizedOrder == null ||
                (!normalizedOrder.equalsIgnoreCase("asc") && !normalizedOrder.equalsIgnoreCase("desc"))) {
            throw new InvalidRequestException("exception.order.invalid.quoted");
        }

        Sort.Direction direction =
                normalizedOrder.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(offset, max, Sort.by(direction, normalizedSort));

        Product currentProduct = productRepository.findById(productId)
                .orElseThrow(() -> new InvalidRequestException("exception.product.notFound"));

        if (Boolean.TRUE.equals(currentProduct.getIsDeleted())) {
            throw new InvalidRequestException("exception.product.deleted");
        }

        if (!currentProduct.getIsActive()) {
            throw new InvalidRequestException("exception.product.notActive");
        }

        Category category = currentProduct.getCategory();

        if (category == null) {
            throw new InvalidRequestException("exception.product.category.notFound");
        }

        List<Category> leafCategories = getLeafCategories(category);

        List<UUID> categoryIds = leafCategories.stream()
                .map(Category::getId)
                .toList();

        Page<Product> productPage =
                productRepository.findByCategoryIdInAndIsActiveTrueAndIsDeletedFalse(categoryIds, pageable);

        return productPage.getContent().stream()
                .filter(p -> !p.getId().equals(productId)) // ❗ exclude current product
                .map(product -> {

                    List<ProductVariation> variations =
                            productVariationRepository.findByProductAndIsActiveTrue(product);

                    if (variations.isEmpty()) {
                        return null;
                    }

                    return CustomerProductListResponseDto.builder()
                            .productId(product.getId())
                            .name(product.getName())
                            .brand(product.getBrand())
                            .categoryName(product.getCategory().getName())
                            .variations(variations.stream().map(this::mapVariationToDto).toList())
                            .build();
                })
                .filter(Objects::nonNull)
                .toList();
    }
}
