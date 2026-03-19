package com.example.Ecommerce_DemoProject.service.impl;

import com.example.Ecommerce_DemoProject.dto.product.CustomerProductListResponseDto;
import com.example.Ecommerce_DemoProject.dto.product.ProductVariationResponseDto;
import com.example.Ecommerce_DemoProject.entity.Category;
import com.example.Ecommerce_DemoProject.entity.Product;
import com.example.Ecommerce_DemoProject.entity.ProductVariation;
import com.example.Ecommerce_DemoProject.exception.InvalidRequestException;
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import com.example.Ecommerce_DemoProject.repository.CategoryRepository;
import com.example.Ecommerce_DemoProject.repository.ProductRepository;
import com.example.Ecommerce_DemoProject.repository.ProductVariationRepository;
import com.example.Ecommerce_DemoProject.repository.UserRepository;
import com.example.Ecommerce_DemoProject.service.AdminProductService;
import com.example.Ecommerce_DemoProject.service.EmailService;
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
import java.util.UUID;

@Service
public class AdminProductServiceImpl implements AdminProductService {

    private final ProductRepository productRepository;
    private final ProductVariationRepository productVariationRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final MetadataValidator metadataValidator;
    private final ImageStorageService imageStorageService;
    private final MessageResolver messageResolver;

    public AdminProductServiceImpl(
            ProductRepository productRepository,
            ProductVariationRepository productVariationRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository,
            EmailService emailService,
            MetadataValidator metadataValidator,
            ImageStorageService imageStorageService,
            MessageResolver messageResolver
    ) {
        this.productRepository = productRepository;
        this.productVariationRepository = productVariationRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.metadataValidator = metadataValidator;
        this.imageStorageService = imageStorageService;
        this.messageResolver = messageResolver;
    }

    private ProductVariationResponseDto mapVariation(ProductVariation v) {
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

    private CustomerProductListResponseDto mapProduct(Product product) {

        List<ProductVariation> variations =
                productVariationRepository.findByProduct(product);

        CustomerProductListResponseDto dto = new CustomerProductListResponseDto();

        dto.setProductId(product.getId());
        dto.setName(product.getName());
        dto.setBrand(product.getBrand());
        dto.setCategoryName(
                product.getCategory() != null ? product.getCategory().getName() : null
        );

        dto.setVariations(
                variations.stream().map(this::mapVariation).toList()
        );

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerProductListResponseDto> viewAllProducts(
            int max,
            int offset,
            String sort,
            String order,
            UUID categoryId,
            UUID productId,
            UUID sellerId
    ) {

        if (max <= 0) throw new InvalidRequestException("exception.pagination.max.positive");
        if (offset < 0) throw new InvalidRequestException("exception.pagination.offset.negative");

        if (sort == null || sort.isBlank()) sort = "id";

        List<String> allowedSort = List.of("id", "name", "brand");
        if (!allowedSort.contains(sort)) {
            throw new InvalidRequestException("exception.sort.invalid");
        }

        if (order == null || (!order.equalsIgnoreCase("asc") && !order.equalsIgnoreCase("desc"))) {
            throw new InvalidRequestException("exception.order.invalid");
        }

        Sort.Direction direction =
                order.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(offset, max, Sort.by(direction, sort));

        Page<Product> productPage;

        if (sellerId != null) {
            boolean exists = userRepository.existsById(sellerId);

            if (!exists) {
                throw new InvalidRequestException(
                        messageResolver.getMessage("exception.seller.notFound.id", sellerId)
                );
            }
        }

        if (productId != null) {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new InvalidRequestException("exception.product.notFound"));

            if (sellerId != null &&
                    (product.getSeller() == null ||
                            !product.getSeller().getId().equals(sellerId))) {

                throw new InvalidRequestException("exception.product.sellerMismatch");
            }

            return List.of(mapProduct(product));
        }

        if (categoryId != null) {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new InvalidRequestException("exception.category.notFound"));

            List<UUID> categoryIds = getLeafCategories(category)
                    .stream().map(Category::getId).toList();

            if (sellerId != null) {
                productPage = productRepository
                        .findBySellerIdAndCategoryIdIn(sellerId, categoryIds, pageable);
            } else {
                productPage = productRepository
                        .findByCategoryIdIn(categoryIds, pageable);
            }
        }
        else if (sellerId != null) {
            productPage = productRepository.findBySellerId(sellerId, pageable);
        }
        else {
            productPage = productRepository.findAll(pageable);
        }

        return productPage.getContent()
                .stream()
                .map(this::mapProduct)
                .toList();
    }

    @Override
    @Transactional
    public void activateDeactivateProduct(UUID productId, boolean active) {

        if (productId == null) {
            throw new InvalidRequestException("exception.product.id.null");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new InvalidRequestException(
                        messageResolver.getMessage("exception.product.notFound.id", productId)
                ));

        if (Boolean.TRUE.equals(product.getIsActive()) == active) {
            throw new InvalidRequestException(
                    active ? "exception.product.alreadyActive" : "exception.product.alreadyInactive"
            );
        }

        if (active) {
            List<ProductVariation> variations =
                    productVariationRepository.findByProduct(product);

            boolean hasActiveVariation = variations.stream()
                    .anyMatch(v -> Boolean.TRUE.equals(v.getIsActive()));

            if (!hasActiveVariation) {
                throw new InvalidRequestException(
                        "exception.product.activate.noActiveVariation"
                );
            }
        }

        product.setIsActive(active);
        productRepository.save(product);

        String email = product.getSeller().getEmail();

        if (active) {
            emailService.sendProductActivatedEmail(email, product.getName());
        } else {
            emailService.sendProductDeactivatedEmail(email, product.getName());
        }

    }

}
