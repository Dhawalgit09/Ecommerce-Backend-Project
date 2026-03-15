package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.ApiDataResponseDto;
import com.example.Ecommerce_DemoProject.dto.ApiResponseDto;
import com.example.Ecommerce_DemoProject.dto.MetadataFieldCreateRequestDto;
import com.example.Ecommerce_DemoProject.entity.CategoryMetadataField;
import com.example.Ecommerce_DemoProject.exception.MetadataFieldAlreadyExistsException;
import com.example.Ecommerce_DemoProject.repository.CategoryMetadataFieldRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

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
}
