package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.ApiResponseDto;
import com.example.Ecommerce_DemoProject.dto.CustomerRegisterRequestDto;
import com.example.Ecommerce_DemoProject.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponseDto> registerCustomer(
            @Valid @RequestBody CustomerRegisterRequestDto request
    ) {
        customerService.registerCustomer(request);
        ApiResponseDto response = new ApiResponseDto(
                "Registration successful. Please check your email to activate account.",
                HttpStatus.CREATED.value(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
