package com.example.Ecommerce_DemoProject.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiDataResponseDto {

    private String message;

    private Object data;

    private int status;

    private LocalDateTime timestamp;
}
