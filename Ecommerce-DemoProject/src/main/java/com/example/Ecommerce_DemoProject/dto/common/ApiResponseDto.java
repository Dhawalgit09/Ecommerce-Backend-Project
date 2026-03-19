package com.example.Ecommerce_DemoProject.dto.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ApiResponseDto {

    private String message;
    private int status;
    private LocalDateTime timestamp;
}
