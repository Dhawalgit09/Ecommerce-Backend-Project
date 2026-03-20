package com.example.Ecommerce_DemoProject.service.impl;

import com.example.Ecommerce_DemoProject.dto.common.ApiDataResponseDto;
import com.example.Ecommerce_DemoProject.dto.category.CategoryFieldDto;
import com.example.Ecommerce_DemoProject.dto.category.MetadataFieldResponseDto;
import com.example.Ecommerce_DemoProject.entity.Category;
import com.example.Ecommerce_DemoProject.entity.CategoryMetadataFieldValues;
import com.example.Ecommerce_DemoProject.repository.CategoryRepository;
import com.example.Ecommerce_DemoProject.service.SellerCategoryService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class SellerCategoryServiceImpl implements SellerCategoryService {

    private final CategoryRepository categoryRepository;

    public SellerCategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public ApiDataResponseDto getAllLeafCategories() {

        List<Category> leafCategories = categoryRepository.findLeafCategories();
        if(leafCategories.isEmpty()){
            return ApiDataResponseDto.builder()
                    .message("No categories found")
                    .data(Collections.emptyList())
                    .status(200)
                    .timestamp(LocalDateTime.now())
                    .build();
        }
        List<CategoryFieldDto> responseList = new ArrayList<>();

        for (Category category : leafCategories) {

            List<MetadataFieldResponseDto> metadataList = new ArrayList<>();

            if (category.getMetadataFields() != null) {

                for (CategoryMetadataFieldValues metadata : category.getMetadataFields()) {

                    List<String> values =
                            Arrays.asList(metadata.getFieldValues().split(","));
                    metadataList.add(
                            MetadataFieldResponseDto.builder()
                                    .fieldName(metadata.getCategoryMetadataField().getName())
                                    .fieldValues(values)
                                    .build()
                    );
                }
            }
            responseList.add(
                    CategoryFieldDto.builder()
                            .categoryId(category.getId())
                            .categoryName(category.getName())
                            .parentCategoryChain(getParentChain(category))
                            .metadataFields(metadataList)
                            .build()
            );
        }

        return ApiDataResponseDto.builder()
                .message("Leaf categories fetched successfully")
                .data(responseList)
                .status(200)
                .timestamp(LocalDateTime.now())
                .build();
    }

    private List<String> getParentChain(Category category) {

        List<String> parentChain = new ArrayList<>();

        Category parent = category.getParentCategory();

        while (parent != null) {

            parentChain.add(parent.getName());

            parent = parent.getParentCategory();
        }

        Collections.reverse(parentChain);

        return parentChain;
    }
}
