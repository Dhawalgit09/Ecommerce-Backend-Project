package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.category.AddCategoryMetadataFieldValuesDto;
import com.example.Ecommerce_DemoProject.dto.common.ApiDataResponseDto;
import com.example.Ecommerce_DemoProject.dto.category.CategoryResponseDto;
import com.example.Ecommerce_DemoProject.dto.category.CreateCategoryDto;
import com.example.Ecommerce_DemoProject.dto.category.MetadataFieldCreateRequestDto;
import com.example.Ecommerce_DemoProject.dto.category.UpdateCategoryDto;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface AdminCategoryService {

    ApiDataResponseDto addMetadataField(MetadataFieldCreateRequestDto dto);

    ApiDataResponseDto getAllMetadataFields(Integer max, Integer offset, String sort, String order, String query);

    UUID addCategory(CreateCategoryDto dto);

    Page<CategoryResponseDto> viewAllCategories(
            Integer max,
            Integer offset,
            String sort,
            String order,
            UUID categoryId
    );

    UUID updateCategory(UUID categoryId, UpdateCategoryDto dto);

    ApiDataResponseDto addMetadataFieldValues(AddCategoryMetadataFieldValuesDto dto);
}
