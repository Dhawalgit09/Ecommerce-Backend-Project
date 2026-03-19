package com.example.Ecommerce_DemoProject.service.impl;

import com.example.Ecommerce_DemoProject.dto.category.AddCategoryMetadataFieldValuesDto;
import com.example.Ecommerce_DemoProject.dto.category.CategoryMetadataFieldResponseDto;
import com.example.Ecommerce_DemoProject.dto.category.CategoryResponseDto;
import com.example.Ecommerce_DemoProject.dto.category.CreateCategoryDto;
import com.example.Ecommerce_DemoProject.dto.category.MetadataFieldCreateRequestDto;
import com.example.Ecommerce_DemoProject.dto.category.UpdateCategoryDto;
import com.example.Ecommerce_DemoProject.dto.common.ApiDataResponseDto;
import com.example.Ecommerce_DemoProject.entity.Category;
import com.example.Ecommerce_DemoProject.entity.CategoryMetadataField;
import com.example.Ecommerce_DemoProject.entity.CategoryMetadataFieldValues;
import com.example.Ecommerce_DemoProject.exception.CategoryNotFoundException;
import com.example.Ecommerce_DemoProject.exception.InvalidRequestException;
import com.example.Ecommerce_DemoProject.exception.MetadataFieldAlreadyExistsException;
import com.example.Ecommerce_DemoProject.repository.CategoryMetadataFieldRepository;
import com.example.Ecommerce_DemoProject.repository.CategoryMetadataFieldValuesRepository;
import com.example.Ecommerce_DemoProject.repository.CategoryRepository;
import com.example.Ecommerce_DemoProject.repository.ProductRepository;
import com.example.Ecommerce_DemoProject.service.AdminCategoryService;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminCategoryServiceImpl implements AdminCategoryService {

    private final CategoryMetadataFieldRepository metadataFieldRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMetadataFieldValuesRepository categoryMetadataFieldValuesRepository;

    public AdminCategoryServiceImpl(
            CategoryMetadataFieldRepository metadataFieldRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            CategoryMetadataFieldValuesRepository categoryMetadataFieldValuesRepository
    ) {
        this.metadataFieldRepository = metadataFieldRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.categoryMetadataFieldValuesRepository = categoryMetadataFieldValuesRepository;
    }

    @Override
    @Transactional
    public ApiDataResponseDto addMetadataField(MetadataFieldCreateRequestDto dto) {

        String fieldName = dto.getFieldName().trim();

        if (metadataFieldRepository.findByNameIgnoreCase(fieldName).isPresent()) {
            throw new MetadataFieldAlreadyExistsException(
                    "Metadata field with name '" + fieldName + "' already exists"
            );
        }

        CategoryMetadataField field = new CategoryMetadataField();
        field.setName(fieldName);

        CategoryMetadataField savedField = metadataFieldRepository.save(field);

        return new ApiDataResponseDto(
                "Metadata field created successfully",
                savedField.getId(),
                200,
                LocalDateTime.now()
        );
    }

    @Override
    public ApiDataResponseDto getAllMetadataFields(Integer max, Integer offset,
                                                    String sort, String order, String query) {

        if (max == null) max = 10;
        if (offset == null) offset = 0;
        if (sort == null) sort = "name";
        if (order == null) order = "asc";

        if (max <= 0 || max > 50)
            throw new InvalidRequestException("Max must be between 1 and 50");

        if (offset < 0)
            throw new InvalidRequestException("Offset cannot be negative");

        Set<String> allowedSortFields = Set.of("id", "name");

        if (!allowedSortFields.contains(sort))
            throw new InvalidRequestException("Invalid sort field");

        Sort.Direction direction;

        if (order.equalsIgnoreCase("asc"))
            direction = Sort.Direction.ASC;
        else if (order.equalsIgnoreCase("desc"))
            direction = Sort.Direction.DESC;
        else
            throw new InvalidRequestException("Order must be asc or desc");

        Pageable pageable = PageRequest.of(offset, max, Sort.by(direction, sort));

        Page<CategoryMetadataField> page;

        if (query != null && !query.isBlank())
            page = metadataFieldRepository.findByNameContainingIgnoreCase(query, pageable);
        else
            page = metadataFieldRepository.findAll(pageable);

        List<CategoryMetadataFieldResponseDto> response =
                page.getContent()
                        .stream()
                        .map(field -> new CategoryMetadataFieldResponseDto(
                                field.getId(),
                                field.getName()
                        ))
                        .collect(Collectors.toList());

        return new ApiDataResponseDto(
                "Metadata fields fetched successfully",
                response,
                200,
                LocalDateTime.now()
        );
    }

    @Override
    public UUID addCategory(CreateCategoryDto dto) {

        String name = dto.getName().trim().toLowerCase();
        Category parentCategory = null;

        if (dto.getParentCategoryId() != null) {

            parentCategory = categoryRepository.findById(dto.getParentCategoryId())
                    .orElseThrow(() -> new InvalidRequestException("Parent category not found"));

            if (parentCategory.getName().equalsIgnoreCase(name)) {
                throw new RuntimeException("Category name cannot be same as its parent category");
            }

            if (productRepository.existsByCategory_Id(parentCategory.getId())) {
                throw new InvalidRequestException("Parent category already has products");
            }
        }

        if (parentCategory == null) {

            categoryRepository.findByNameAndParentCategoryIsNull(name)
                    .ifPresent(c -> {
                        throw new InvalidRequestException("Category already exists at root level");
                    });

        } else {

            categoryRepository.findByNameAndParentCategory_Id(name, parentCategory.getId())
                    .ifPresent(c -> {
                        throw new InvalidRequestException("Category already exists under this parent");
                    });
        }

        Category category = new Category();

        category.setName(name);
        category.setParentCategory(parentCategory);
        categoryRepository.save(category);

        return category.getId();
    }


    @Override
    public Page<CategoryResponseDto> viewAllCategories(
            Integer max,
            Integer offset,
            String sort,
            String order,
            UUID categoryId) {

        if (max <= 0 || offset < 0) {
            throw new InvalidRequestException("Invalid pagination parameters");
        }

        List<String> allowedFields = Arrays.asList("id", "name");

        if (!allowedFields.contains(sort)) {
            throw new InvalidRequestException("Invalid sort field: " + sort);
        }

        Sort.Direction direction =
                order.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(offset, max, Sort.by(direction, sort));

        List<CategoryResponseDto> responseList = new ArrayList<>();
        if (categoryId != null) {

            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() ->
                            new CategoryNotFoundException("Category not found"));

            CategoryResponseDto dto = new CategoryResponseDto();

            dto.setId(category.getId());
            dto.setName(category.getName());
            dto.setParentHierarchy(getParentHierarchy(category));
            dto.setChildCategories(getChildren(category));
            dto.setMetadataFields(getMetadata(category));

            responseList.add(dto);

            return new PageImpl<>(responseList, pageable, 1);
        }

        Page<Category> categoryPage = categoryRepository.findAll(pageable);

        for (Category category : categoryPage.getContent()) {

            CategoryResponseDto dto = new CategoryResponseDto();

            dto.setId(category.getId());

            dto.setName(category.getName());

            dto.setParentHierarchy(getParentHierarchy(category));

            dto.setChildCategories(getChildren(category));
            dto.setMetadataFields(getMetadata(category));

            responseList.add(dto);
        }

        return new PageImpl<>(responseList, pageable, categoryPage.getTotalElements());
    }

    private List<String> getParentHierarchy(Category category) {

        List<String> parents = new ArrayList<>();

        Category current = category.getParentCategory();

        while (current != null) {

            parents.add(current.getName());

            current = current.getParentCategory();
        }

        return parents;
    }

    private List<String> getChildren(Category category) {

        List<String> childrenNames = new ArrayList<>();

        if (category.getChildren() != null) {

            for (Category child : category.getChildren()) {

                childrenNames.add(child.getName());
            }
        }
        return childrenNames;
    }

    private Map<String, List<String>> getMetadata(Category category) {

        Map<String, List<String>> metadataMap = new HashMap<>();

        List<CategoryMetadataFieldValues> values =
                categoryMetadataFieldValuesRepository.findByCategory(category);

        for (CategoryMetadataFieldValues value : values) {

            String fieldName =
                    value.getCategoryMetadataField().getName();

            List<String> fieldValues =
                    Arrays.asList(value.getFieldValues().split(","));

            metadataMap.put(fieldName, fieldValues);
        }

        return metadataMap;
    }


    @Override
    @Transactional
    public UUID updateCategory(UUID categoryId, UpdateCategoryDto dto) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new CategoryNotFoundException("Category not found"));

        String newName = dto.getName().trim().toLowerCase();

        if (category.getName().equalsIgnoreCase(newName)) {
            throw new InvalidRequestException("Category name is same as the existing name");
        }
        Category parent = category.getParentCategory();

        if (parent != null && parent.getName().equalsIgnoreCase(newName)) {
            throw new InvalidRequestException(
                    "Category name cannot be same as its parent category"
            );
        }

        if (parent == null) {

            categoryRepository.findByNameAndParentCategoryIsNull(newName)
                    .ifPresent(existing -> {

                        if (!existing.getId().equals(categoryId)) {
                            throw new InvalidRequestException(
                                    "Category already exists at root level"
                            );
                        }
                    });

        }
        else {

            categoryRepository.findByNameAndParentCategory_Id(newName, parent.getId())
                    .ifPresent(existing -> {

                        if (!existing.getId().equals(categoryId)) {
                            throw new InvalidRequestException(
                                    "Category already exists under this parent"
                            );
                        }
                    });
        }

        category.setName(newName);

        categoryRepository.save(category);

        return category.getId();
    }

    @Override
    @Transactional
    public ApiDataResponseDto addMetadataFieldValues(AddCategoryMetadataFieldValuesDto dto) {

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() ->
                        new CategoryNotFoundException("Category not found"));

        CategoryMetadataField metadataField =
                metadataFieldRepository.findById(dto.getMetadataFieldId())
                        .orElseThrow(() ->
                                new InvalidRequestException("Metadata field not found"));

        if(category.getChildren() != null && !category.getChildren().isEmpty()){
            throw new InvalidRequestException(
                    "Metadata can only be assigned to leaf categories"
            );
        }
        List<String> values = dto.getValues();

        if (values == null || values.isEmpty()) {
            throw new InvalidRequestException("At least one value must be provided");
        }

        List<String> cleanedValues = values.stream()
                .map(String::trim)
                .map(String::toLowerCase)
                .peek(v -> {
                    if (v.contains(",")) {
                        throw new InvalidRequestException(
                                "Value cannot contain comma"
                        );
                    }
                })
                .filter(v -> !v.isEmpty())
                .toList();

        if (cleanedValues.isEmpty()) {
            throw new InvalidRequestException("Values cannot be empty");
        }

        Set<String> uniqueValues = new HashSet<>(cleanedValues);

        if (uniqueValues.size() != cleanedValues.size()) {
            throw new InvalidRequestException("Values must be unique");
        }

        if (categoryMetadataFieldValuesRepository
                .findByCategoryAndCategoryMetadataField(category, metadataField)
                .isPresent()) {

            throw new InvalidRequestException(
                    "Metadata field already assigned to this category"
            );
        }

        String joinedValues = String.join(",", uniqueValues);

        CategoryMetadataFieldValues entity = new CategoryMetadataFieldValues();

        entity.setCategory(category);
        entity.setCategoryMetadataField(metadataField);
        entity.setFieldValues(joinedValues);

        CategoryMetadataFieldValues saved =
                categoryMetadataFieldValuesRepository.save(entity);

        return new ApiDataResponseDto(
                "Metadata field values added successfully",
                saved.getId(),
                200,
                LocalDateTime.now()
        );
    }
}