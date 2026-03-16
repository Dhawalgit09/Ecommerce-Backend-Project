package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.ApiDataResponseDto;
import com.example.Ecommerce_DemoProject.dto.CustomerCategoryResponseDto;
import com.example.Ecommerce_DemoProject.entity.Category;
import com.example.Ecommerce_DemoProject.exception.CategoryNotFoundException;
import com.example.Ecommerce_DemoProject.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerCategoryService {

    private final CategoryRepository categoryRepository;

    public ApiDataResponseDto listCategories(UUID categoryId) {

        List<Category> categories;

        if (categoryId == null) {
            categories = categoryRepository.findByParentCategoryIsNull();
        }
        else {
            Category parentCategory = categoryRepository.findById(categoryId)
                    .orElseThrow(() ->
                            new CategoryNotFoundException("Category not found"));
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

            CustomerCategoryResponseDto dto = new CustomerCategoryResponseDto(
                    category.getId(),
                    category.getName(),
                    metadataFields,
                    parentChain
            );

            responseList.add(dto);
        }

        return new ApiDataResponseDto(
                "Categories fetched successfully",
                responseList,
                200,
                LocalDateTime.now()
        );
    }
}
