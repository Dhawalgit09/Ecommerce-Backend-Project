package com.example.Ecommerce_DemoProject.service.impl;

import com.example.Ecommerce_DemoProject.exception.InvalidRequestException;
import com.example.Ecommerce_DemoProject.service.ImageStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.S3Object;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ImageStorageServiceImpl implements ImageStorageService {

    private static final List<String> ALLOWED_EXTENSIONS =
            List.of("jpg", "jpeg", "png", "bmp");
    private static final Logger log = LoggerFactory.getLogger(ImageStorageServiceImpl.class);

    private final S3Client s3Client;
    private final String bucketName;
    private final String baseUrl;

    public ImageStorageServiceImpl(
            S3Client s3Client,
            @Value("${aws.s3.bucket-name}") String bucketName,
            @Value("${aws.s3.base-url}") String baseUrl
    ) {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
        this.baseUrl = baseUrl;
    }

    @Override
    public void saveUserImage(UUID userId, MultipartFile image) {
        validateImage(image);

        String extension = getExtension(image);
        String keyPrefix = "users/" + userId;

        deleteObjectsByPrefix(keyPrefix + ".");
        uploadFile(keyPrefix + "." + extension, image);
    }

    @Override
    public String getUserImageUrl(UUID userId) {
        return findSingleFileUrl("users/" + userId + ".");
    }

    @Override
    public void saveVariationPrimaryImage(UUID productId, UUID variationId, MultipartFile image) {
        validateImage(image);

        String extension = getExtension(image);
        String keyPrefix = "products/" + productId + "/variations/" + variationId;

        deleteObjectsByPrefix(keyPrefix + ".");
        uploadFile(keyPrefix + "." + extension, image);
    }

    @Override
    public String getVariationPrimaryImageUrl(UUID productId, UUID variationId) {
        return findSingleFileUrl("products/" + productId + "/variations/" + variationId + ".");
    }

    @Override
    public void replaceVariationSecondaryImages(
            UUID productId,
            UUID variationId,
            List<MultipartFile> images
    ) {
        String keyPrefix = "products/" + productId + "/variations/" + variationId + "/";

        deleteObjectsByPrefix(keyPrefix);

        if (images == null || images.isEmpty()) {
            return;
        }

        int index = 1;
        for (MultipartFile image : images) {
            if (image == null || image.isEmpty()) {
                continue;
            }

            validateImage(image);
            String key = keyPrefix + "secondary-" + index + "." + getExtension(image);
            uploadFile(key, image);
            index++;
        }
    }

    @Override
    public List<String> getVariationSecondaryImageUrls(UUID productId, UUID variationId) {
        String keyPrefix = "products/" + productId + "/variations/" + variationId + "/";
        return listObjectsByPrefix(keyPrefix).stream()
                .map(S3Object::key)
                .sorted(Comparator.naturalOrder())
                .map(this::buildFileUrl)
                .toList();
    }

    @Override
    public void validateImage(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new InvalidRequestException("exception.image.required");
        }

        String extension = getExtension(image);

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new InvalidRequestException("exception.image.format.invalid");
        }
    }

    private String getExtension(MultipartFile image) {
        String originalFilename = image.getOriginalFilename();

        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new InvalidRequestException("exception.image.format.invalid");
        }

        return originalFilename.substring(originalFilename.lastIndexOf('.') + 1)
                .toLowerCase(Locale.ROOT);
    }

    private void uploadFile(String key, MultipartFile image) {
        try {
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(image.getContentType())
                    .build();

            s3Client.putObject(request, RequestBody.fromBytes(image.getBytes()));
        } catch (IOException | S3Exception ex) {
            log.error("Failed to upload image to S3. bucket={}, key={}", bucketName, key, ex);
            throw new InvalidRequestException("exception.image.save.failed");
        }
    }

    private void deleteObjectsByPrefix(String prefix) {
        List<S3Object> objects = listObjectsByPrefix(prefix);
        for (S3Object object : objects) {
            try {
                s3Client.deleteObject(DeleteObjectRequest.builder()
                        .bucket(bucketName)
                        .key(object.key())
                        .build());
            } catch (S3Exception ex) {
                log.error("Failed to delete image from S3. bucket={}, key={}", bucketName, object.key(), ex);
                throw new InvalidRequestException("exception.image.update.failed");
            }
        }
    }

    private String findSingleFileUrl(String prefix) {
        return listObjectsByPrefix(prefix).stream()
                .map(S3Object::key)
                .findFirst()
                .map(this::buildFileUrl)
                .orElse(null);
    }

    private List<S3Object> listObjectsByPrefix(String prefix) {
        try {
            ListObjectsV2Request request = ListObjectsV2Request.builder()
                    .bucket(bucketName)
                    .prefix(prefix)
                    .build();

            ListObjectsV2Response response = s3Client.listObjectsV2(request);
            return response.contents();
        } catch (S3Exception ex) {
            log.error("Failed to list S3 objects. bucket={}, prefix={}", bucketName, prefix, ex);
            throw new InvalidRequestException("exception.image.read.files");
        }
    }

    private String buildFileUrl(String key) {
        return baseUrl + "/" + key;
    }
}
