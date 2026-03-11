package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.AdminCustomerResponseDto;
import com.example.Ecommerce_DemoProject.dto.AdminSellerResponseDto;
import com.example.Ecommerce_DemoProject.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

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
    public Page<AdminSellerResponseDto> getAllSellers(
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "0") int pageOffset,
            @RequestParam(defaultValue = "user.id") String sort,
            @RequestParam(required = false) String email
    ) {

        return adminService.getAllSellers(pageSize, pageOffset, sort, email);
    }
}
