package com.example.Ecommerce_DemoProject.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponseDto {

    private String message;
    private int status;
    private LocalDateTime timestamp;
}
