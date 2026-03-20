package com.example.Ecommerce_DemoProject.service.impl;

import com.example.Ecommerce_DemoProject.dto.category.CategoryFilterResponseDto;
import com.example.Ecommerce_DemoProject.dto.category.CustomerCategoryResponseDto;
import com.example.Ecommerce_DemoProject.dto.category.MetadataFieldResponseDto;
import com.example.Ecommerce_DemoProject.dto.category.PriceRangeDto;
import com.example.Ecommerce_DemoProject.dto.common.ApiDataResponseDto;
import com.example.Ecommerce_DemoProject.entity.Category;
import com.example.Ecommerce_DemoProject.entity.CategoryMetadataFieldValues;
import com.example.Ecommerce_DemoProject.exception.CategoryNotFoundException;
import com.example.Ecommerce_DemoProject.repository.CategoryMetadataFieldValuesRepository;
import com.example.Ecommerce_DemoProject.repository.CategoryRepository;
import com.example.Ecommerce_DemoProject.repository.ProductRepository;
import com.example.Ecommerce_DemoProject.repository.ProductVariationRepository;
import com.example.Ecommerce_DemoProject.service.CustomerCategoryService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class CustomerCategoryServiceImpl implements CustomerCategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ProductVariationRepository productVariationRepository;
    private final CategoryMetadataFieldValuesRepository categoryMetadataFieldValuesRepository;

    public CustomerCategoryServiceImpl(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            ProductVariationRepository productVariationRepository,
            CategoryMetadataFieldValuesRepository categoryMetadataFieldValuesRepository
    ) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.productVariationRepository = productVariationRepository;
        this.categoryMetadataFieldValuesRepository = categoryMetadataFieldValuesRepository;
    }

    @Override
    public ApiDataResponseDto listCategories(UUID categoryId) {

        List<Category> categories;

        if (categoryId == null) {
            categories = categoryRepository.findByParentCategoryIsNull();
        } else {
            Category parentCategory = categoryRepository.findById(categoryId)
                    .orElseThrow(() ->
                            new CategoryNotFoundException("exception.category.notFound"));
            categories = categoryRepository.findByParentCategory(parentCategory);
        }

        List<CustomerCategoryResponseDto> responseList = new ArrayList<>();

        for (Category category : categories) {

            List<String> metadataFields = new ArrayList<>();

            if (category.getMetadataFields() != null) {
                category.getMetadataFields()
                        .forEach(values ->
                                metadataFields.add(
                                        values.getCategoryMetadataField().getName()
                                ));
            }

            List<String> parentChain = new ArrayList<>();

            Category parent = category.getParentCategory();

            while (parent != null) {

                parentChain.add(parent.getName());
                parent = parent.getParentCategory();
            }

            responseList.add(
                    CustomerCategoryResponseDto.builder()
                            .categoryId(category.getId())
                            .categoryName(category.getName())
                            .metadataFields(metadataFields)
                            .parentCategoryChain(parentChain)
                            .build()
            );
        }

        return ApiDataResponseDto.builder()
                .message("Categories fetched successfully")
                .data(responseList)
                .status(200)
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Override
    public CategoryFilterResponseDto getCategoryFilters(UUID categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException("exception.category.notFound"));

        List<UUID> categoryIds = new ArrayList<>();
        collectCategoryIds(category, categoryIds);

        List<MetadataFieldResponseDto> metadataResponse = getMetadataFields(category);

        List<String> brands = productRepository.findDistinctBrandsByCategoryIds(categoryIds);

        List<Object[]> priceRange = productVariationRepository.findPriceRangeByCategoryIds(categoryIds);

        Double minPrice = null;
        Double maxPrice = null;

        if (!priceRange.isEmpty()) {

            Object[] result = priceRange.get(0);

            if (result[0] != null) {
                minPrice = ((Number) result[0]).doubleValue();
            }

            if (result[1] != null) {
                maxPrice = ((Number) result[1]).doubleValue();
            }
        }

        PriceRangeDto priceRangeDto = PriceRangeDto.builder()
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .build();

        return CategoryFilterResponseDto.builder()
                .metadataFields(metadataResponse)
                .brands(brands)
                .priceRange(priceRangeDto)
                .build();
    }

    private void collectCategoryIds(Category category, List<UUID> ids) {

        ids.add(category.getId());

        if (category.getChildren() != null) {
            for (Category child : category.getChildren()) {
                collectCategoryIds(child, ids);
            }
        }
    }

    private List<MetadataFieldResponseDto> getMetadataFields(Category category) {

        List<CategoryMetadataFieldValues> metadataFields =
                categoryMetadataFieldValuesRepository.findByCategory(category);

        List<MetadataFieldResponseDto> response = new ArrayList<>();

        for (CategoryMetadataFieldValues field : metadataFields) {

            String fieldName = field.getCategoryMetadataField().getName();

            List<String> values =
                    Arrays.stream(field.getFieldValues().split(","))
                            .map(String::trim)
                            .toList();

            response.add(
                    MetadataFieldResponseDto.builder()
                            .fieldName(fieldName)
                            .fieldValues(values)
                            .build()
            );
        }

        return response;
    }
}
