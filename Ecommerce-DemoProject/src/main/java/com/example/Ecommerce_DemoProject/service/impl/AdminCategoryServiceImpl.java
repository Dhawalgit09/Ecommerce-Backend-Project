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
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import com.example.Ecommerce_DemoProject.repository.CategoryMetadataFieldRepository;
import com.example.Ecommerce_DemoProject.repository.CategoryMetadataFieldValuesRepository;
import com.example.Ecommerce_DemoProject.repository.CategoryRepository;
import com.example.Ecommerce_DemoProject.repository.ProductRepository;
import com.example.Ecommerce_DemoProject.service.AdminCategoryService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.Flow;
import java.util.stream.Collectors;
@Service
public class AdminCategoryServiceImpl implements AdminCategoryService {
    private static final int MAX_PAGE_SIZE = 50;
    private final CategoryMetadataFieldRepository metadataFieldRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMetadataFieldValuesRepository categoryMetadataFieldValuesRepository;
    private final MessageResolver messageResolver;

    public AdminCategoryServiceImpl(
            CategoryMetadataFieldRepository metadataFieldRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            CategoryMetadataFieldValuesRepository categoryMetadataFieldValuesRepository,
            MessageResolver messageResolver
    ) {
        this.metadataFieldRepository = metadataFieldRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.categoryMetadataFieldValuesRepository = categoryMetadataFieldValuesRepository;
        this.messageResolver = messageResolver;
    }

    @Override
    @Transactional
    public ApiDataResponseDto addMetadataField(MetadataFieldCreateRequestDto dto) {

        String fieldName = dto.getFieldName().trim();

        if (metadataFieldRepository.findByNameIgnoreCase(fieldName).isPresent()) {
            throw new MetadataFieldAlreadyExistsException(
                    messageResolver.getMessage("exception.metadata.field.exists", fieldName)
            );
        }

        CategoryMetadataField field = new CategoryMetadataField();
        field.setName(fieldName);

        CategoryMetadataField savedField = metadataFieldRepository.save(field);

        return ApiDataResponseDto.builder()
                .message("Metadata field created successfully")
                .data(savedField.getId())
                .status(201)
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Override
    public ApiDataResponseDto getAllMetadataFields(Integer max, Integer offset,
                                                    String sort, String order, String query) {

        if (max == null) max = 10;
        if (offset == null) offset = 0;
        if (sort == null || sort.isBlank()) sort = "name";
        if (order == null || order.isBlank()) order = "asc";

        if (max <= 0 || max > MAX_PAGE_SIZE)
            throw new InvalidRequestException("exception.pagination.max.range");

        if (offset < 0)
            throw new InvalidRequestException("exception.pagination.offset.negative");

        Set<String> allowedSortFields = Set.of("id", "name");

        if (!allowedSortFields.contains(sort))
            throw new InvalidRequestException("exception.sort.invalid");

        Sort.Direction direction;

        if (order.equalsIgnoreCase("asc"))
            direction = Sort.Direction.ASC;
        else if (order.equalsIgnoreCase("desc"))
            direction = Sort.Direction.DESC;
        else
            throw new InvalidRequestException("exception.order.invalid");

        Pageable pageable = PageRequest.of(offset, max, Sort.by(direction, sort));

        Page<CategoryMetadataField> page;

        String normalizedQuery = query == null ? null : query.trim();
        if (normalizedQuery != null && !normalizedQuery.isBlank())
            page = metadataFieldRepository.findByNameContainingIgnoreCase(normalizedQuery, pageable);
        else
            page = metadataFieldRepository.findAll(pageable);

        List<CategoryMetadataFieldResponseDto> response =
                page.getContent()
                        .stream()
                        .map(field -> CategoryMetadataFieldResponseDto.builder()
                                .id(field.getId())
                                .name(field.getName())
                                .build())
                        .collect(Collectors.toList());

        return ApiDataResponseDto.builder()
                .message("Metadata fields fetched successfully")
                .data(response)
                .status(200)
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Override
    public UUID addCategory(CreateCategoryDto dto) {

        String name = dto.getName().trim().toLowerCase();
        Category parentCategory = null;

        if (dto.getParentCategoryId() != null) {

            parentCategory = categoryRepository.findById(dto.getParentCategoryId())
                    .orElseThrow(() -> new InvalidRequestException("exception.category.parent.notFound"));

            if (parentCategory.getName().equalsIgnoreCase(name)) {
                throw new InvalidRequestException("exception.category.name.sameAsParent");
            }

            if (productRepository.existsByCategory_Id(parentCategory.getId())) {
                throw new InvalidRequestException("exception.category.parent.hasProducts");
            }

            validateNameAgainstAncestors(parentCategory, name);
        }

        if (parentCategory == null) {

            categoryRepository.findByNameAndParentCategoryIsNull(name)
                    .ifPresent(c -> {
                        throw new InvalidRequestException("exception.category.root.exists");
                    });

        } else {

            categoryRepository.findByNameAndParentCategory_Id(name, parentCategory.getId())
                    .ifPresent(c -> {
                        throw new InvalidRequestException("exception.category.child.exists");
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

        if (max == null) {
            max = 10;
        }
        if (offset == null) {
            offset = 0;
        }
        if (sort == null || sort.isBlank()) {
            sort = "name";
        }
        if (order == null || order.isBlank()) {
            order = "asc";
        }
        if (max <= 0 || max > MAX_PAGE_SIZE || offset < 0) {
            throw new InvalidRequestException(
                    max > MAX_PAGE_SIZE
                            ? "exception.pagination.max.range"
                            : "exception.pagination.invalid"
            );
        }

        List<String> allowedFields = Arrays.asList("id", "name");

        if (!allowedFields.contains(sort)) {
            throw new InvalidRequestException(
                    messageResolver.getMessage("exception.sort.invalid.field", sort)
            );
        }

        Sort.Direction direction;
        if (order.equalsIgnoreCase("desc")) {
            direction = Sort.Direction.DESC;
        } else if (order.equalsIgnoreCase("asc")) {
            direction = Sort.Direction.ASC;
        } else {
            throw new InvalidRequestException("exception.order.invalid");
        }

        Pageable pageable = PageRequest.of(offset, max, Sort.by(direction, sort));

        List<CategoryResponseDto> responseList = new ArrayList<>();
        if (categoryId != null) {

            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() ->
                            new CategoryNotFoundException("exception.category.notFound"));

            responseList.add(
                    CategoryResponseDto.builder()
                            .id(category.getId())
                            .name(category.getName())
                            .parentHierarchy(getParentHierarchy(category))
                            .childCategories(getChildren(category))
                            .metadataFields(getMetadata(category))
                            .build()
            );

            return new PageImpl<>(responseList, pageable, 1);
        }

        Page<Category> categoryPage = categoryRepository.findAll(pageable);

        for (Category category : categoryPage.getContent()) {

            responseList.add(
                    CategoryResponseDto.builder()
                            .id(category.getId())
                            .name(category.getName())
                            .parentHierarchy(getParentHierarchy(category))
                            .childCategories(getChildren(category))
                            .metadataFields(getMetadata(category))
                            .build()
            );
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
                        new CategoryNotFoundException("exception.category.notFound"));

        String newName = dto.getName().trim().toLowerCase();

        if (category.getName().equalsIgnoreCase(newName)) {
            throw new InvalidRequestException("exception.category.name.sameAsExisting");
        }
        Category parent = category.getParentCategory();

        if (parent != null && parent.getName().equalsIgnoreCase(newName)) {
            throw new InvalidRequestException(
                    "exception.category.name.sameAsParent"
            );
        }

        if (parent != null) {
            validateNameAgainstAncestors(parent, newName);
        }
        validateNameWithinSubtree(category, newName, categoryId);

        if (parent == null) {

            categoryRepository.findByNameAndParentCategoryIsNull(newName)
                    .ifPresent(existing -> {

                        if (!existing.getId().equals(categoryId)) {
                            throw new InvalidRequestException(
                                    "exception.category.root.exists"
                            );
                        }
                    });

        }
        else {

            categoryRepository.findByNameAndParentCategory_Id(newName, parent.getId())
                    .ifPresent(existing -> {

                        if (!existing.getId().equals(categoryId)) {
                            throw new InvalidRequestException(
                                    "exception.category.child.exists"
                            );
                        }
                    });
        }

        category.setName(newName);
        categoryRepository.save(category);

        return category.getId();
    }

    private void validateNameAgainstAncestors(Category category, String name) {

        Category current = category;
        while (current != null) {
            if (!Boolean.TRUE.equals(current.getIsDeleted())
                    && current.getName().equalsIgnoreCase(name)) {
                throw new InvalidRequestException("exception.category.exists.tree");
            }
            current = current.getParentCategory();
        }
    }

    private void validateNameWithinSubtree(Category category, String name, UUID excludedCategoryId) {

        if (category == null || Boolean.TRUE.equals(category.getIsDeleted())) {
            return;
        }

        if ((excludedCategoryId == null || !category.getId().equals(excludedCategoryId))
                && category.getName().equalsIgnoreCase(name)) {
            throw new InvalidRequestException("exception.category.exists.tree");
        }

        List<Category> children = categoryRepository.findByParentCategory(category);
        for (Category child : children) {
            validateNameWithinSubtree(child, name, excludedCategoryId);
        }
    }

    @Override
    @Transactional
    public ApiDataResponseDto addMetadataFieldValues(AddCategoryMetadataFieldValuesDto dto) {

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() ->
                        new CategoryNotFoundException("exception.category.notFound"));

        CategoryMetadataField metadataField =
                metadataFieldRepository.findById(dto.getMetadataFieldId())
                        .orElseThrow(() ->
                                new InvalidRequestException("exception.metadata.field.notFound"));

        if(category.getChildren() != null && !category.getChildren().isEmpty()){
            throw new InvalidRequestException(
                    "exception.metadata.leafCategory.only"
            );
        }
        List<String> values = dto.getValues();

        if (values == null || values.isEmpty()) {
            throw new InvalidRequestException("exception.metadata.values.required");
        }

        List<String> cleanedValues = values.stream()
                .map(String::trim)
                .map(String::toLowerCase)
                .peek(v -> {
                    if (v.contains(",")) {
                        throw new InvalidRequestException(
                                "exception.metadata.value.comma"
                        );
                    }
                })
                .filter(v -> !v.isEmpty())
                .toList();

        if (cleanedValues.isEmpty()) {
            throw new InvalidRequestException("exception.metadata.values.empty");
        }

        Set<String> uniqueValues = new HashSet<>(cleanedValues);

        if (uniqueValues.size() != cleanedValues.size()) {
            throw new InvalidRequestException("exception.metadata.values.unique");
        }

        if (categoryMetadataFieldValuesRepository
                .findByCategoryAndCategoryMetadataField(category, metadataField)
                .isPresent()) {

            throw new InvalidRequestException(
                    "exception.metadata.field.alreadyAssigned"
            );
        }

        String joinedValues = String.join(",", uniqueValues);

        CategoryMetadataFieldValues entity = new CategoryMetadataFieldValues();

        entity.setCategory(category);
        entity.setCategoryMetadataField(metadataField);
        entity.setFieldValues(joinedValues);

        CategoryMetadataFieldValues saved =
                categoryMetadataFieldValuesRepository.save(entity);

        return ApiDataResponseDto.builder()
                .message("Metadata field values added successfully")
                .data(saved.getId())
                .status(201)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
