package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.common.ApiDataResponseDto;
import com.example.Ecommerce_DemoProject.dto.common.ApiResponseDto;
import com.example.Ecommerce_DemoProject.dto.product.AddProductRequestDto;
import com.example.Ecommerce_DemoProject.dto.product.AddProductVariationRequestDto;
import com.example.Ecommerce_DemoProject.dto.product.CustomerProductViewResponseDto;
import com.example.Ecommerce_DemoProject.dto.product.ProductResponseDto;
import com.example.Ecommerce_DemoProject.dto.product.ProductVariationResponseDto;
import com.example.Ecommerce_DemoProject.dto.product.ProductWithCategoryResponseDto;
import com.example.Ecommerce_DemoProject.dto.product.UpdateProductRequestDto;
import com.example.Ecommerce_DemoProject.dto.product.UpdateProductVariationRequestDto;
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import com.example.Ecommerce_DemoProject.service.AdminProductService;
import com.example.Ecommerce_DemoProject.service.CustomerCategoryService;
import com.example.Ecommerce_DemoProject.service.CustomerProductService;
import com.example.Ecommerce_DemoProject.service.SellerProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/product")
public class ProductController {

    private final SellerProductService sellerProductService;
    private final CustomerProductService customerProductService;
    private final AdminProductService adminProductService;
    private final MessageResolver messageResolver;

    public ProductController(
            SellerProductService sellerProductService,
            CustomerProductService customerProductService,
            AdminProductService adminProductService,
            MessageResolver messageResolver
    ) {
        this.sellerProductService = sellerProductService;
        this.customerProductService = customerProductService;
        this.adminProductService = adminProductService;
        this.messageResolver = messageResolver;
    }

    @PreAuthorize("hasRole('SELLER')")
    @PostMapping("/seller/add-product")
    public ResponseEntity<ApiDataResponseDto> addProduct(
            @Valid @RequestBody AddProductRequestDto dto) {

        ProductResponseDto response = sellerProductService.addProduct(dto);
        return ResponseEntity.ok(
                ApiDataResponseDto.builder()
                        .message(messageResolver.getMessage("success.product.add"))
                        .data(response)
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @PreAuthorize("hasRole('SELLER')")
    @PostMapping(value = "/seller/add-variation", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiDataResponseDto> addVariation(
            @Valid @RequestPart("data") AddProductVariationRequestDto dto,
            @RequestPart("primaryImageName") MultipartFile primaryImage,
            @RequestPart(value = "secondaryImages", required = false) List<MultipartFile> secondaryImages) {

        ProductVariationResponseDto response =
                sellerProductService.addVariation(dto, primaryImage, secondaryImages);

        return ResponseEntity.ok(
                ApiDataResponseDto.builder()
                        .message(messageResolver.getMessage("success.product.variation.add"))
                        .data(response)
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @PreAuthorize("hasRole('SELLER')")
    @GetMapping("/seller/view-products")
    public ResponseEntity<ApiDataResponseDto> getAllProducts(
            @RequestParam(defaultValue = "10") int max,
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String order,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) UUID productId
    ) {

        Page<ProductWithCategoryResponseDto> response =
                sellerProductService.getAllSellerProducts(
                        max, offset, sort, order, query, productId
                );

        return ResponseEntity.ok(
                ApiDataResponseDto.builder()
                        .message(messageResolver.getMessage("success.products.fetch"))
                        .data(response.getContent())
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PreAuthorize("hasRole('SELLER')")
    @GetMapping("/seller/view-variations")
    public ResponseEntity<ApiDataResponseDto> getAllVariations(
            @RequestParam UUID productId,
            @RequestParam(defaultValue = "10") int max,
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String order,
            @RequestParam(required = false) UUID variationId
    ) {

        Page<ProductVariationResponseDto> response =
                sellerProductService.getAllProductVariations(
                        max, offset, sort, order, productId, variationId
                );

        return ResponseEntity.ok(
                ApiDataResponseDto.builder()
                        .message(messageResolver.getMessage("success.product.variations.fetch"))
                        .data(response.getContent())
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PreAuthorize("hasRole('SELLER')")
    @DeleteMapping("/seller/delete-product/{productId}")
    public ResponseEntity<ApiResponseDto> deleteProduct(
            @PathVariable UUID productId) {

        sellerProductService.deleteProduct(productId);

        return ResponseEntity.ok(
                ApiResponseDto.builder()
                        .message(messageResolver.getMessage("success.product.delete"))
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PreAuthorize("hasRole('SELLER')")
    @PutMapping("/seller/update-product/{productId}")
    public ResponseEntity<ApiDataResponseDto> updateProduct(
            @PathVariable UUID productId,
            @Valid @RequestBody UpdateProductRequestDto dto) {

        ProductResponseDto response =
                sellerProductService.updateProduct(productId, dto);

        return ResponseEntity.ok(
                ApiDataResponseDto.builder()
                        .message(messageResolver.getMessage("success.product.update"))
                        .data(response)
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PreAuthorize("hasRole('SELLER')")
    @PutMapping(value = "/seller/update-variation/{variationId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiDataResponseDto> updateVariation(
            @PathVariable UUID variationId,
            @Valid @RequestPart("data") UpdateProductVariationRequestDto dto,
            @RequestPart(value = "primaryImageName", required = false) MultipartFile primaryImage,
            @RequestPart(value = "secondaryImages", required = false) List<MultipartFile> secondaryImages) {

        ProductVariationResponseDto response =
                sellerProductService.updateProductVariation(
                        variationId,
                        dto,
                        primaryImage,
                        secondaryImages
                );

        return ResponseEntity.ok(
                ApiDataResponseDto.builder()
                        .message(messageResolver.getMessage("success.product.variation.update"))
                        .data(response)
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/customer/view-product/{productId}")
    public ResponseEntity<ApiDataResponseDto> viewProduct(
            @PathVariable UUID productId) {

        CustomerProductViewResponseDto response =
                customerProductService.viewProduct(productId);

        return ResponseEntity.ok(
                ApiDataResponseDto.builder()
                        .message(messageResolver.getMessage("success.product.fetch"))
                        .data(response)
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/customer/view-products")
    public ResponseEntity<ApiDataResponseDto> viewAllProducts(
            @RequestParam(defaultValue = "10") int max,
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String order,
            @RequestParam(required = false) UUID categoryId
    ) {

        var response = customerProductService
                .viewAllProducts(max, offset, sort, order, categoryId);

        return ResponseEntity.ok(
                ApiDataResponseDto.builder()
                        .message(messageResolver.getMessage("success.products.fetch"))
                        .data(response)
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/customer/view-similar-products/{productId}")
    public ResponseEntity<ApiDataResponseDto> viewSimilarProducts(
            @PathVariable UUID productId,
            @RequestParam(defaultValue = "10") int max,
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String order
    ) {

        var response = customerProductService
                .viewSimilarProducts(productId, max, offset, sort, order);

        return ResponseEntity.ok(
                ApiDataResponseDto.builder()
                        .message(messageResolver.getMessage("success.products.similar.fetch"))
                        .data(response)
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/view-products")
    public ResponseEntity<ApiDataResponseDto> adminViewProducts(
            @RequestParam(defaultValue = "10") int max,
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String order,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID productId,
            @RequestParam(required = false) UUID sellerId
    ) {

        var response = adminProductService.viewAllProducts(
                max, offset, sort, order, categoryId, productId,sellerId
        );

        return ResponseEntity.ok(
                ApiDataResponseDto.builder()
                        .message(messageResolver.getMessage("success.admin.products.fetch"))
                        .data(response)
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/activate-deactivate/{productId}")
    public ResponseEntity<ApiResponseDto> activateDeactivateProduct(
            @PathVariable UUID productId,
            @RequestParam boolean active
    ) {

        adminProductService.activateDeactivateProduct(productId, active);

        return ResponseEntity.ok(
                ApiResponseDto.builder()
                        .message(active ? messageResolver.getMessage("success.product.activate")
                                : messageResolver.getMessage("success.product.deactivate"))
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }
}
