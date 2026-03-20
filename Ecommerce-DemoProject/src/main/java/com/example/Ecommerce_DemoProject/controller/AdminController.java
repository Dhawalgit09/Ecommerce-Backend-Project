package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.admin.AdminCustomerResponseDto;
import com.example.Ecommerce_DemoProject.dto.admin.AdminSellerResponseDto;
import com.example.Ecommerce_DemoProject.dto.common.ApiDataResponseDto;
import com.example.Ecommerce_DemoProject.dto.common.ApiResponseDto;
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import com.example.Ecommerce_DemoProject.service.AdminService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final MessageResolver messageResolver;

    public AdminController(AdminService adminService, MessageResolver messageResolver) {
        this.adminService = adminService;
        this.messageResolver = messageResolver;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/customers")
    public Page<AdminCustomerResponseDto> getAllCustomers(@RequestParam(defaultValue = "10") int pageSize,
                                                          @RequestParam(defaultValue = "0") int pageOffset,
                                                          @RequestParam(defaultValue = "user.id") String sort,
                                                          @RequestParam(required = false) String email
    ) {

        return adminService.getAllCustomers(
                pageSize,
                pageOffset,
                sort,
                email
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/sellers")
    public ResponseEntity<ApiDataResponseDto> getAllSellers(
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "0") int pageOffset,
            @RequestParam(defaultValue = "user.id") String sort,
            @RequestParam(required = false) String email
    ) {
        Page<AdminSellerResponseDto> response = adminService.getAllSellers(pageSize, pageOffset, sort, email);

        ApiDataResponseDto dataResponse = ApiDataResponseDto.builder()
                .message(messageResolver.getMessage("success.admin.sellers.fetch"))
                .data(response)
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(dataResponse,HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/customers/{customerId}/activate")
    public ResponseEntity<ApiResponseDto> activateCustomer(
            @PathVariable UUID customerId
    ) {

        adminService.activateCustomer(customerId);

        ApiResponseDto response = ApiResponseDto.builder()
                .message(messageResolver.getMessage("success.admin.customer.activate"))
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("customers/{customerId}/deactivate")
    public ResponseEntity<ApiResponseDto> deactivateCustomer(
            @PathVariable UUID customerId) {

        adminService.deactivateCustomer(customerId);

        ApiResponseDto response = ApiResponseDto.builder()
                .message(messageResolver.getMessage("success.admin.customer.deactivate"))
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/sellers/{sellerId}/activate")
    public ResponseEntity<ApiResponseDto> activateSeller(
            @PathVariable UUID sellerId
    ) {

        adminService.activateSeller(sellerId);

        ApiResponseDto response = ApiResponseDto.builder()
                .message(messageResolver.getMessage("success.admin.seller.activate"))
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/sellers/{sellerId}/deactivate")
    public ResponseEntity<ApiResponseDto> deactivateSeller(
            @PathVariable UUID sellerId) {

        adminService.deactivateSeller(sellerId);

        ApiResponseDto response = ApiResponseDto.builder()
                .message(messageResolver.getMessage("success.admin.seller.deactivate"))
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }
}
