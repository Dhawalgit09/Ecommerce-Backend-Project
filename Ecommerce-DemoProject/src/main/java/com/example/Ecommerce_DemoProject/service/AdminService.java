package com.example.Ecommerce_DemoProject.service;

import com.example.Ecommerce_DemoProject.dto.AdminCustomerResponseDto;
import com.example.Ecommerce_DemoProject.entity.Customer;
import com.example.Ecommerce_DemoProject.repository.CustomerRepository;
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

    public Page<AdminCustomerResponseDto> getAllCustomers(int pageSize, int pageOffset, String sort, String email) {

        Pageable pageable = PageRequest.of(pageOffset, pageSize, Sort.by(Sort.Direction.ASC,sort));

        Page<Customer> customers;

        if (email != null && !email.isBlank()) {

            customers = customerRepository
                    .findByUserEmailContainingIgnoreCase(email, pageable);

        } else {
            customers = customerRepository.findAll(pageable);
        }
        return customers.map(this::convertToDto);
    }

    private AdminCustomerResponseDto convertToDto(Customer customer) {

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
}

