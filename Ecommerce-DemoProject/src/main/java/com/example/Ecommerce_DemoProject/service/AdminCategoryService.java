package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.ApiDataResponseDto;
import com.example.Ecommerce_DemoProject.dto.ApiResponseDto;
import com.example.Ecommerce_DemoProject.dto.CategoryMetadataFieldResponseDto;
import com.example.Ecommerce_DemoProject.dto.MetadataFieldCreateRequestDto;
import com.example.Ecommerce_DemoProject.entity.CategoryMetadataField;
import com.example.Ecommerce_DemoProject.exception.InvalidRequestException;
import com.example.Ecommerce_DemoProject.exception.MetadataFieldAlreadyExistsException;
import com.example.Ecommerce_DemoProject.repository.CategoryMetadataFieldRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminCategoryService {

    private final CategoryMetadataFieldRepository metadataFieldRepository;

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
}
