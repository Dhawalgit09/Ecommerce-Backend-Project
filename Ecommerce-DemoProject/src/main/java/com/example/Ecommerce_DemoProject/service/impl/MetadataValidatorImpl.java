package com.example.Ecommerce_DemoProject.service.impl;

import com.example.Ecommerce_DemoProject.entity.CategoryMetadataFieldValues;
import com.example.Ecommerce_DemoProject.entity.Product;
import com.example.Ecommerce_DemoProject.exception.InvalidRequestException;
import com.example.Ecommerce_DemoProject.repository.CategoryMetadataFieldValuesRepository;
import com.example.Ecommerce_DemoProject.service.MetadataValidator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class MetadataValidatorImpl implements MetadataValidator {

    private final CategoryMetadataFieldValuesRepository repository;
    private final ObjectMapper objectMapper;

    public MetadataValidatorImpl(
            CategoryMetadataFieldValuesRepository repository,
            ObjectMapper objectMapper
    ) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }


    @Override
    public Map<String, String> validate(Product product, String metadata) {
        return validateParsedMetadata(product, parseJsonMetadata(metadata));
    }

    @Override
    public Map<String, String> validate(Product product, Map<String, Object> metadata) {

        Map<String, String> metadataMap = convertRawMetadataMap(metadata);
        return validateParsedMetadata(product, metadataMap);
    }

    private Map<String, String> validateParsedMetadata(Product product, Map<String, String> metadataMap) {

        if (metadataMap.isEmpty()) {
            throw new InvalidRequestException("Metadata must contain at least one field");
        }

        List<CategoryMetadataFieldValues> allowedFields =
                repository.findByCategory(product.getCategory());

        Map<String, Set<String>> allowedMap = new HashMap<>();

        for (CategoryMetadataFieldValues field : allowedFields) {
            String key = field.getCategoryMetadataField().getName().toLowerCase();

            Set<String> values = Arrays.stream(field.getFieldValues().split(","))
                    .map(v -> v.trim().toLowerCase())
                    .collect(Collectors.toSet());

            allowedMap.put(key, values);
        }

        for (Map.Entry<String, String> entry : metadataMap.entrySet()) {

            String key = entry.getKey().toLowerCase();
            String value = entry.getValue().toLowerCase();

            if (!allowedMap.containsKey(key)) {
                throw new InvalidRequestException("Invalid metadata field: " + key);
            }

            if (!allowedMap.get(key).contains(value)) {
                throw new InvalidRequestException("Invalid value for field: " + key);
            }
        }

        return new TreeMap<>(metadataMap);
    }

    @Override
    public String normalizeMetadata(Map<String, String> metadataMap) {
        try {
            return objectMapper.writeValueAsString(new TreeMap<>(metadataMap));
        } catch (JsonProcessingException ex) {
            throw new InvalidRequestException("Invalid metadata format");
        }
    }

    @Override
    public String normalizeStoredMetadata(String metadata) {
        Map<String, String> metadataMap = parseStoredMetadata(metadata);
        return normalizeMetadata(metadataMap);
    }

    @Override
    public Map<String, String> parseStoredMetadata(String metadata) {
        try {
            return parseJsonMetadata(metadata);
        } catch (InvalidRequestException ex) {
            return parseLegacyMetadata(metadata);
        }
    }

    private Map<String, String> convertRawMetadataMap(Map<String, Object> rawMap) {

        if (rawMap == null || rawMap.isEmpty()) {
            throw new InvalidRequestException("Metadata must contain at least one field");
        }

        Map<String, String> map = new TreeMap<>();

        for (Map.Entry<String, Object> entry : rawMap.entrySet()) {

            String key = entry.getKey() == null ? "" : entry.getKey().trim().toLowerCase();
            Object rawValue = entry.getValue();

            if (key.isEmpty() || rawValue == null) {
                throw new InvalidRequestException("Metadata key/value cannot be empty");
            }

            if (rawValue instanceof Map || rawValue instanceof Collection) {
                throw new InvalidRequestException("Metadata values must be plain text or number");
            }

            String value = String.valueOf(rawValue).trim().toLowerCase();

            if (value.isEmpty()) {
                throw new InvalidRequestException("Metadata key/value cannot be empty");
            }

            map.put(key, value);
        }

        return map;
    }

    private Map<String, String> parseJsonMetadata(String metadata) {

        if (metadata == null || metadata.isBlank()) {
            throw new InvalidRequestException("Metadata must be a valid JSON object");
        }

        Map<String, Object> rawMap;

        try {
            rawMap = objectMapper.readValue(
                    metadata,
                    new TypeReference<Map<String, Object>>() {
                    }
            );
        } catch (Exception ex) {
            throw new InvalidRequestException("Metadata must be a valid JSON object");
        }

        return convertRawMetadataMap(rawMap);
    }

    private Map<String, String> parseLegacyMetadata(String metadata) {

        if (metadata == null || metadata.isBlank()) {
            throw new InvalidRequestException("Invalid metadata format");
        }

        String cleanedMetadata = metadata.replaceAll("[{}]", "").trim();

        if (cleanedMetadata.isEmpty()) {
            throw new InvalidRequestException("Invalid metadata format");
        }

        Map<String, String> map = new TreeMap<>();

        try {
            String[] pairs = cleanedMetadata.split(",");

            for (String pair : pairs) {
                String[] keyValue = pair.split("=");

                if (keyValue.length != 2) {
                    throw new InvalidRequestException("Invalid metadata format");
                }

                String key = keyValue[0].trim().toLowerCase();
                String value = keyValue[1].trim().toLowerCase();

                if (key.isEmpty() || value.isEmpty()) {
                    throw new InvalidRequestException("Metadata key/value cannot be empty");
                }

                map.put(key, value);
            }
        } catch (InvalidRequestException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new InvalidRequestException("Invalid metadata format");
        }

        return map;
    }


}
