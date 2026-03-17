package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.entity.CategoryMetadataFieldValues;
import com.example.Ecommerce_DemoProject.entity.Product;
import com.example.Ecommerce_DemoProject.exception.InvalidRequestException;
import com.example.Ecommerce_DemoProject.repository.CategoryMetadataFieldValuesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class MetadataValidator {

    private final CategoryMetadataFieldValuesRepository repository;


    public Map<String, String> validate(Product product, String metadata) {

        Map<String, String> metadataMap = parseMetadata(metadata);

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

    private Map<String, String> parseMetadata(String metadata) {

        Map<String, String> map = new HashMap<>();

        try {
            String[] pairs = metadata.split(",");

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

        } catch (Exception e) {
            throw new InvalidRequestException("Invalid metadata format");
        }

        return map;
    }


}
