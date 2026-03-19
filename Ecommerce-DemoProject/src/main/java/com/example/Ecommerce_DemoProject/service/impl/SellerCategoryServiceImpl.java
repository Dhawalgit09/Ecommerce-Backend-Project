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
            return new ApiDataResponseDto(
                    "No categories found",
                    Collections.emptyList(),
                    200,
                    LocalDateTime.now()
            );
        }
        List<CategoryFieldDto> responseList = new ArrayList<>();

        for (Category category : leafCategories) {

            CategoryFieldDto categoryDto = new CategoryFieldDto();

            categoryDto.setCategoryId(category.getId());
            categoryDto.setCategoryName(category.getName());

            categoryDto.setParentCategoryChain(getParentChain(category));

            List<MetadataFieldResponseDto> metadataList = new ArrayList<>();

            if (category.getMetadataFields() != null) {

                for (CategoryMetadataFieldValues metadata : category.getMetadataFields()) {

                    MetadataFieldResponseDto metadataDto = new MetadataFieldResponseDto();

                    metadataDto.setFieldName(
                            metadata.getCategoryMetadataField().getName()
                    );

                    List<String> values =
                            Arrays.asList(metadata.getFieldValues().split(","));

                    metadataDto.setFieldValues(values);

                    metadataList.add(metadataDto);
                }
            }

            categoryDto.setMetadataFields(metadataList);

            responseList.add(categoryDto);
        }

        return new ApiDataResponseDto(
                "Leaf categories fetched successfully",
                responseList,
                200,
                LocalDateTime.now()
        );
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
