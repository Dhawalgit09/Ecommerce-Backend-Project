package com.example.Ecommerce_DemoProject.dto;

import lombok.Data;

import java.util.List;

@Data
public class MetadataFieldResponseDto {

    private String fieldName;

    private List<String> fieldValues;
}
