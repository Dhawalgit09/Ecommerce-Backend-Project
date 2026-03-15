package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.ApiDataResponseDto;
import com.example.Ecommerce_DemoProject.dto.MetadataFieldCreateRequestDto;
import com.example.Ecommerce_DemoProject.service.AdminCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {

    private final AdminCategoryService adminCategoryService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/metadata-field")
    public ResponseEntity<ApiDataResponseDto> addMetadataField(
            @Valid @RequestBody MetadataFieldCreateRequestDto dto
    ) {

        ApiDataResponseDto response = adminCategoryService.addMetadataField(dto);

        return ResponseEntity.ok(response);
    }
}
