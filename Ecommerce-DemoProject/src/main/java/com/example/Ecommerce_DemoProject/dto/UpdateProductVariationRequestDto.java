package com.example.Ecommerce_DemoProject.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateProductVariationRequestDto {

    private Integer quantityAvailable;
    private Double price;
    private String metadata;
    private MultipartFile primaryImageName;
    private List<MultipartFile> secondaryImages;
    private Boolean isActive;
}
