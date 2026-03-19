package com.example.Ecommerce_DemoProject.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface ImageStorageService {

    void saveUserImage(UUID userId, MultipartFile image);

    String getUserImageUrl(UUID userId);

    void saveVariationPrimaryImage(UUID productId, UUID variationId, MultipartFile image);

    String getVariationPrimaryImageUrl(UUID productId, UUID variationId);

    void replaceVariationSecondaryImages(UUID productId, UUID variationId, List<MultipartFile> images);

    List<String> getVariationSecondaryImageUrls(UUID productId, UUID variationId);

    void validateImage(MultipartFile image);
}
