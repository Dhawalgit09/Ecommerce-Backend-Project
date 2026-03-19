package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.common.ApiDataResponseDto;
import com.example.Ecommerce_DemoProject.dto.category.CategoryFilterResponseDto;

import java.util.UUID;

public interface CustomerCategoryService {

    ApiDataResponseDto listCategories(UUID categoryId);

    CategoryFilterResponseDto getCategoryFilters(UUID categoryId);
}
