package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.AdminCustomerResponseDto;
import com.example.Ecommerce_DemoProject.dto.AdminSellerResponseDto;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface AdminService {

    Page<AdminCustomerResponseDto> getAllCustomers(int pageSize, int pageOffset, String sort, String email);

    Page<AdminSellerResponseDto> getAllSellers(int pageSize, int pageOffset, String sort, String email);

    void activateCustomer(UUID customerId);

    void deactivateCustomer(UUID customerId);

    void activateSeller(UUID sellerId);

    void deactivateSeller(UUID sellerId);
}
