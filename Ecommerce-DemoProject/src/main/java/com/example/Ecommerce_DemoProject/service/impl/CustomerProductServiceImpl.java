package com.example.Ecommerce_DemoProject.service.impl;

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

    @Override
    @Transactional(readOnly = true)
    public List<CustomerProductListResponseDto> viewAllProducts(
            int max,
            int offset,
            String sort,
            String order,
            UUID categoryId
    ) {

        if (max <= 0) {
            throw new InvalidRequestException("exception.pagination.max.positive");
        }

        if (offset < 0) {
            throw new InvalidRequestException("exception.pagination.offset.negative");
        }

        List<String> allowedSortFields = List.of("id", "name", "brand");

        if (!allowedSortFields.contains(sort)) {
            throw new InvalidRequestException(
                    messageResolver.getMessage("exception.sort.invalid.field", sort)
            );
        }

        if (sort == null || sort.isBlank()) {
            sort = "id";
        }

        if (!order.equalsIgnoreCase("asc") && !order.equalsIgnoreCase("desc")) {
            throw new InvalidRequestException("exception.order.invalid.quoted");
        }

        Sort.Direction direction =
                order.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(offset, max, Sort.by(direction, sort));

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

                    CustomerProductListResponseDto dto = new CustomerProductListResponseDto();

                    dto.setProductId(product.getId());
                    dto.setName(product.getName());
                    dto.setBrand(product.getBrand());
                    dto.setCategoryName(product.getCategory().getName());

                    List<ProductVariationResponseDto> variationDtos =
                            variations.stream()
                                    .map(this::mapVariationToDto)
                                    .toList();

                    dto.setVariations(variationDtos);

                    return dto;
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

        if (productId == null) {
            throw new InvalidRequestException("exception.product.id.null");
        }

        if (max <= 0) {
            throw new InvalidRequestException("exception.pagination.max.positive");
        }

        if (offset < 0) {
            throw new InvalidRequestException("exception.pagination.offset.negative");
        }

        if (sort == null || sort.isBlank()) {
            sort = "id";
        }

        List<String> allowedSortFields = List.of("id", "name", "brand");

        if (!allowedSortFields.contains(sort)) {
            throw new InvalidRequestException(
                    messageResolver.getMessage("exception.sort.invalid.field", sort)
            );
        }

        if (order == null ||
                (!order.equalsIgnoreCase("asc") && !order.equalsIgnoreCase("desc"))) {
            throw new InvalidRequestException("exception.order.invalid.quoted");
        }

        Sort.Direction direction =
                order.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(offset, max, Sort.by(direction, sort));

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

                    CustomerProductListResponseDto dto =
                            new CustomerProductListResponseDto();

                    dto.setProductId(product.getId());
                    dto.setName(product.getName());
                    dto.setBrand(product.getBrand());
                    dto.setCategoryName(product.getCategory().getName());

                    List<ProductVariationResponseDto> variationDtos =
                            variations.stream()
                                    .map(this::mapVariationToDto)
                                    .toList();

                    dto.setVariations(variationDtos);

                    return dto;
                })
                .filter(Objects::nonNull)
                .toList();
    }
}
