package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.ApiDataResponseDto;
import com.example.Ecommerce_DemoProject.dto.CategoryFilterResponseDto;

import java.util.UUID;

public interface CustomerCategoryService {

    ApiDataResponseDto listCategories(UUID categoryId);

    CategoryFilterResponseDto getCategoryFilters(UUID categoryId);
}
