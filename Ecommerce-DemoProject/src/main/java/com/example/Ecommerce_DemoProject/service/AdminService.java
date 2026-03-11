package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.AdminCustomerResponseDto;
import com.example.Ecommerce_DemoProject.dto.AdminSellerResponseDto;
import com.example.Ecommerce_DemoProject.entity.Customer;
import com.example.Ecommerce_DemoProject.entity.Seller;
import com.example.Ecommerce_DemoProject.repository.CustomerRepository;
import com.example.Ecommerce_DemoProject.repository.SellerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final CustomerRepository customerRepository;
    private final SellerRepository sellerRepository;

    private AdminCustomerResponseDto convertCustomerToDto(Customer customer) {

        AdminCustomerResponseDto dto = new AdminCustomerResponseDto();

        dto.setId(customer.getUser().getId());

        dto.setEmail(customer.getUser().getEmail());

        dto.setActive(customer.getUser().isActive());

        String fullName =
                customer.getUser().getFirstName() + " " +
                        customer.getUser().getLastName();

        dto.setFullName(fullName);

        return dto;
    }

    private AdminSellerResponseDto convertSellerToDto(Seller seller) {

        AdminSellerResponseDto dto = new AdminSellerResponseDto();

        dto.setId(seller.getUser().getId());

        dto.setEmail(seller.getUser().getEmail());

        dto.setActive(seller.getUser().isActive());

        String fullName =
                seller.getUser().getFirstName() + " " +
                        seller.getUser().getLastName();

        dto.setFullName(fullName);

        dto.setCompanyName(seller.getCompanyName());

        dto.setCompanyAddress(seller.getCompanyAddress());

        dto.setCompanyContact(seller.getCompanyContact());

        return dto;
    }

    public Page<AdminCustomerResponseDto> getAllCustomers(int pageSize, int pageOffset, String sort, String email) {

        Pageable pageable = PageRequest.of(pageOffset, pageSize, Sort.by(Sort.Direction.ASC,sort));

        Page<Customer> customers;

        if (email != null && !email.isBlank()) {

            customers = customerRepository
                    .findByUserEmailContainingIgnoreCase(email, pageable);

        } else {
            customers = customerRepository.findAll(pageable);
        }
        return customers.map(this::convertCustomerToDto);
    }


    public Page<AdminSellerResponseDto> getAllSellers(int pageSize, int pageOffset, String sort, String email) {

        Pageable pageable = PageRequest.of(pageOffset, pageSize, Sort.by(Sort.Direction.ASC,sort));

        Page<Seller> sellers;

        if (email != null && !email.isBlank()) {

            sellers = sellerRepository
                    .findByUserEmailContainingIgnoreCase(email, pageable);

        } else {

            sellers = sellerRepository.findAll(pageable);
        }

        return sellers.map(this::convertSellerToDto);
    }
}

