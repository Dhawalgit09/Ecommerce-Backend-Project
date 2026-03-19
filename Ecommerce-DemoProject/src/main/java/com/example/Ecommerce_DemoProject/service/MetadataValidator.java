package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.entity.Product;

import java.util.Map;

public interface MetadataValidator {

    Map<String, String> validate(Product product, String metadata);

    Map<String, String> validate(Product product, Map<String, Object> metadata);

    String normalizeMetadata(Map<String, String> metadataMap);

    String normalizeStoredMetadata(String metadata);

    Map<String, String> parseStoredMetadata(String metadata);
}
