package com.example.Ecommerce_DemoProject.service.impl;

import com.example.Ecommerce_DemoProject.exception.InvalidRequestException;
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import com.example.Ecommerce_DemoProject.service.ImageStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class ImageStorageServiceImpl implements ImageStorageService {

    private static final List<String> ALLOWED_EXTENSIONS =
            List.of("jpg", "jpeg", "png", "bmp");

    private final Path basePath;
    private final MessageResolver messageResolver;

    public ImageStorageServiceImpl(
            @Value("${app.images.base-path}") String basePath,
            MessageResolver messageResolver
    ) {
        this.basePath = Paths.get(basePath).toAbsolutePath().normalize();
        this.messageResolver = messageResolver;
    }

    @Override
    public void saveUserImage(UUID userId, MultipartFile image) {
        validateImage(image);

        Path userDirectory = basePath.resolve("users");
        createDirectories(userDirectory);
        deleteMatchingFiles(userDirectory, userId.toString());

        saveFile(image, userDirectory.resolve(userId + "." + getExtension(image)));
    }

    @Override
    public String getUserImageUrl(UUID userId) {
        Path userDirectory = basePath.resolve("users");
        return findSingleFileUrl(userDirectory, userId.toString(), "users");
    }

    @Override
    public void saveVariationPrimaryImage(UUID productId, UUID variationId, MultipartFile image) {
        validateImage(image);

        Path variationDirectory = basePath
                .resolve("products")
                .resolve(productId.toString())
                .resolve("variations");

        createDirectories(variationDirectory);
        deleteMatchingFiles(variationDirectory, variationId.toString());

        saveFile(image, variationDirectory.resolve(variationId + "." + getExtension(image)));
    }

    @Override
    public String getVariationPrimaryImageUrl(UUID productId, UUID variationId) {
        Path variationDirectory = basePath
                .resolve("products")
                .resolve(productId.toString())
                .resolve("variations");

        return findSingleFileUrl(
                variationDirectory,
                variationId.toString(),
                "products/" + productId + "/variations"
        );
    }

    @Override
    public void replaceVariationSecondaryImages(
            UUID productId,
            UUID variationId,
            List<MultipartFile> images
    ) {
        Path secondaryDirectory = basePath
                .resolve("products")
                .resolve(productId.toString())
                .resolve("variations")
                .resolve(variationId.toString());

        deleteDirectoryContents(secondaryDirectory);

        if (images == null || images.isEmpty()) {
            return;
        }

        createDirectories(secondaryDirectory);

        int index = 1;
        for (MultipartFile image : images) {
            if (image == null || image.isEmpty()) {
                continue;
            }

            validateImage(image);
            String fileName = "secondary-" + index + "." + getExtension(image);
            saveFile(image, secondaryDirectory.resolve(fileName));
            index++;
        }
    }

    @Override
    public List<String> getVariationSecondaryImageUrls(UUID productId, UUID variationId) {
        Path secondaryDirectory = basePath
                .resolve("products")
                .resolve(productId.toString())
                .resolve("variations")
                .resolve(variationId.toString());

        if (!Files.exists(secondaryDirectory) || !Files.isDirectory(secondaryDirectory)) {
            return List.of();
        }

        try (Stream<Path> files = Files.list(secondaryDirectory)) {
            return files
                    .filter(Files::isRegularFile)
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .map(path -> "/images/products/" + productId + "/variations/"
                            + variationId + "/" + path.getFileName())
                    .toList();
        } catch (IOException ex) {
            throw new InvalidRequestException("exception.image.read.files");
        }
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

    private void saveFile(MultipartFile image, Path filePath) {
        try {
            Files.copy(image.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new InvalidRequestException("exception.image.save.failed");
        }
    }

    private void createDirectories(Path directory) {
        try {
            Files.createDirectories(directory);
        } catch (IOException ex) {
            throw new InvalidRequestException("exception.image.directory.createFailed");
        }
    }

    private void deleteMatchingFiles(Path directory, String prefix) {
        if (!Files.exists(directory) || !Files.isDirectory(directory)) {
            return;
        }

        try (Stream<Path> files = Files.list(directory)) {
            files.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().startsWith(prefix + "."))
                    .forEach(this::deleteFile);
        } catch (IOException ex) {
            throw new InvalidRequestException("exception.image.update.failed");
        }
    }

    private String findSingleFileUrl(Path directory, String prefix, String urlPrefix) {
        if (!Files.exists(directory) || !Files.isDirectory(directory)) {
            return null;
        }

        try (Stream<Path> files = Files.list(directory)) {
            return files
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().startsWith(prefix + "."))
                    .map(path -> "/images/" + urlPrefix + "/" + path.getFileName())
                    .findFirst()
                    .orElse(null);
        } catch (IOException ex) {
            throw new InvalidRequestException("exception.image.read.file");
        }
    }

    private void deleteDirectoryContents(Path directory) {
        if (!Files.exists(directory)) {
            return;
        }

        try (Stream<Path> walk = Files.walk(directory)) {
            List<Path> paths = walk.sorted(Comparator.reverseOrder()).toList();
            for (Path path : paths) {
                if (!path.equals(directory)) {
                    deleteFile(path);
                }
            }

            Files.deleteIfExists(directory);
        } catch (IOException ex) {
            throw new InvalidRequestException("exception.image.update.files.failed");
        }
    }

    private void deleteFile(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ex) {
            throw new InvalidRequestException("exception.image.update.failed");
        }
    }
}
