package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.address.AddressUpdateRequestDto;
import com.example.Ecommerce_DemoProject.dto.address.CustomerAddressResponseDto;
import com.example.Ecommerce_DemoProject.dto.customer.CustomerProfileResponseDto;
import com.example.Ecommerce_DemoProject.dto.customer.CustomerRegisterRequestDto;
import com.example.Ecommerce_DemoProject.dto.customer.UpdateCustomerProfileRequestDto;
import com.example.Ecommerce_DemoProject.dto.auth.UpdatePasswordDto;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface CustomerService {

    void registerCustomer(CustomerRegisterRequestDto request);

    void activateCustomer(String token);

    void resendActivationLink(String email);

    CustomerProfileResponseDto getCustomerProfile(String email);

    List<CustomerAddressResponseDto> viewMyAddresses(Authentication authentication);

    List<String> updateCustomerProfile(
            String email,
            UpdateCustomerProfileRequestDto dto,
            MultipartFile image
    );

    void updatePassword(String email, UpdatePasswordDto dto, String accessToken);

    void addAddress(AddressUpdateRequestDto dto, String email);

    void deleteAddress(UUID addressId, Authentication authentication);

    void updateAddress(UUID addressId, AddressUpdateRequestDto dto, Authentication authentication);
}
