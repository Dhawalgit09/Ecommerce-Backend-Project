package com.example.Ecommerce_DemoProject.dto.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@AllArgsConstructor
public class ErrorResponseDto {

    private String message;
    private int status;
    private Map<String, String> errors;
    private LocalDateTime timestamp;
}