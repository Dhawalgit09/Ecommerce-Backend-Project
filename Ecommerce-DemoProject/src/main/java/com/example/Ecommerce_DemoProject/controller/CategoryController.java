package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.category.AddCategoryMetadataFieldValuesDto;
import com.example.Ecommerce_DemoProject.dto.category.CategoryFilterResponseDto;
import com.example.Ecommerce_DemoProject.dto.category.CategoryResponseDto;
import com.example.Ecommerce_DemoProject.dto.category.CreateCategoryDto;
import com.example.Ecommerce_DemoProject.dto.category.MetadataFieldCreateRequestDto;
import com.example.Ecommerce_DemoProject.dto.category.UpdateCategoryDto;
import com.example.Ecommerce_DemoProject.dto.common.ApiDataResponseDto;
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import com.example.Ecommerce_DemoProject.service.AdminCategoryService;
import com.example.Ecommerce_DemoProject.service.CustomerCategoryService;
import com.example.Ecommerce_DemoProject.service.SellerCategoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/category")
public class CategoryController {

    private final AdminCategoryService adminCategoryService;
    private final SellerCategoryService sellerCategoryService;
    private final CustomerCategoryService customerCategoryService;
    private final MessageResolver messageResolver;

    public CategoryController(
            AdminCategoryService adminCategoryService,
            SellerCategoryService sellerCategoryService,
            CustomerCategoryService customerCategoryService,
            MessageResolver messageResolver
    ) {
        this.adminCategoryService = adminCategoryService;
        this.sellerCategoryService = sellerCategoryService;
        this.customerCategoryService = customerCategoryService;
        this.messageResolver = messageResolver;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/add-metadata-field")
    public ResponseEntity<ApiDataResponseDto> addMetadataField(
            @Valid @RequestBody MetadataFieldCreateRequestDto dto
    ) {

        ApiDataResponseDto response = adminCategoryService.addMetadataField(dto);

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/view-metadata-fields")
    public ResponseEntity<ApiDataResponseDto> getAllMetadataFields(
            @RequestParam(required = false) Integer max,
            @RequestParam(required = false) Integer offset,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String order,
            @RequestParam(required = false) String query
    ) {

        ApiDataResponseDto response =
                adminCategoryService.getAllMetadataFields(max, offset, sort, order, query);

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/add-category")
    public ResponseEntity<ApiDataResponseDto> addCategory(
            @Valid @RequestBody CreateCategoryDto dto) {

        UUID categoryId = adminCategoryService.addCategory(dto);

        return ResponseEntity.ok(
                ApiDataResponseDto.builder()
                        .message(messageResolver.getMessage("success.category.create"))
                        .data(categoryId)
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/view-categories")
    public ResponseEntity<Page<CategoryResponseDto>> viewAllCategories(

            @RequestParam(defaultValue = "10") Integer max,
            @RequestParam(defaultValue = "0") Integer offset,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String order,
            @RequestParam(required = false) UUID categoryId
    ) {

        Page<CategoryResponseDto> response = adminCategoryService.viewAllCategories(max, offset, sort, order, categoryId);

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/category/{id}")
    public ResponseEntity<ApiDataResponseDto> updateCategory(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCategoryDto dto) {

        UUID updatedId = adminCategoryService.updateCategory(id, dto);

        return ResponseEntity.ok(
                ApiDataResponseDto.builder()
                        .message(messageResolver.getMessage("success.category.update"))
                        .data(updatedId)
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/add-metadata-values")
    public ResponseEntity<ApiDataResponseDto> addMetadataFieldValues(
            @Valid @RequestBody AddCategoryMetadataFieldValuesDto dto) {

        ApiDataResponseDto response = adminCategoryService.addMetadataFieldValues(dto);

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('SELLER')")
    @GetMapping("/seller/list-categories")
    public ResponseEntity<ApiDataResponseDto> getAllCategories(){

        ApiDataResponseDto response = sellerCategoryService.getAllLeafCategories();

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/customer/list-categories")
    public ResponseEntity<ApiDataResponseDto> listCategories(
            @RequestParam(required = false) UUID categoryId) {

        ApiDataResponseDto response = customerCategoryService.listCategories(categoryId);

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/customer/filter-details")
    public ApiDataResponseDto getCategoryFilters(@RequestParam UUID categoryId) {

        CategoryFilterResponseDto response =
                customerCategoryService.getCategoryFilters(categoryId);

        return ApiDataResponseDto.builder()
                .message(messageResolver.getMessage("success.category.filter.fetch"))
                .data(response)
                .status(200)
                .timestamp(LocalDateTime.now())
                .build();
    }

}
