package com.example.Ecommerce_DemoProject.dto.common;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SecondaryRow;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ApiDataResponseDto {

    private String message;

    private Object data;

    private int status;

    private LocalDateTime timestamp;
}
