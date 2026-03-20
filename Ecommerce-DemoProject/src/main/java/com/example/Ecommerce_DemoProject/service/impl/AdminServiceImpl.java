package com.example.Ecommerce_DemoProject.service.impl;

import com.example.Ecommerce_DemoProject.dto.admin.AdminCustomerResponseDto;
import com.example.Ecommerce_DemoProject.dto.admin.AdminSellerResponseDto;
import com.example.Ecommerce_DemoProject.entity.Customer;
import com.example.Ecommerce_DemoProject.entity.Seller;
import com.example.Ecommerce_DemoProject.entity.User;
import com.example.Ecommerce_DemoProject.exception.*;
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import com.example.Ecommerce_DemoProject.repository.AddressRepository;
import com.example.Ecommerce_DemoProject.repository.CustomerRepository;
import com.example.Ecommerce_DemoProject.repository.SellerRepository;
import com.example.Ecommerce_DemoProject.repository.UserRepository;
import com.example.Ecommerce_DemoProject.service.AdminService;
import com.example.Ecommerce_DemoProject.service.EmailService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

@Service
public class AdminServiceImpl implements AdminService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("user.id", "user.email", "user.firstName", "user.lastName");

    private final CustomerRepository customerRepository;
    private final SellerRepository sellerRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final AddressRepository addressRepository;
    private final MessageResolver messageResolver;

    public AdminServiceImpl(
            CustomerRepository customerRepository,
            SellerRepository sellerRepository,
            UserRepository userRepository,
            EmailService emailService,
            AddressRepository addressRepository,
            MessageResolver messageResolver
    ) {
        this.customerRepository = customerRepository;
        this.sellerRepository = sellerRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.addressRepository = addressRepository;
        this.messageResolver = messageResolver;
    }

    private AdminCustomerResponseDto convertCustomerToDto(Customer customer) {
        String fullName =
                customer.getUser().getFirstName() + " " +
                        customer.getUser().getLastName();
        return AdminCustomerResponseDto.builder()
                .id(customer.getUser().getId())
                .email(customer.getUser().getEmail())
                .isActive(customer.getUser().isActive())
                .fullName(fullName)
                .build();
    }

    private AdminSellerResponseDto convertSellerToDto(Seller seller) {
        String fullName =
                seller.getUser().getFirstName() + " " +
                        seller.getUser().getLastName();
        AdminSellerResponseDto.AdminSellerResponseDtoBuilder builder = AdminSellerResponseDto.builder()
                .id(seller.getUser().getId())
                .email(seller.getUser().getEmail())
                .active(seller.getUser().isActive())
                .fullName(fullName)
                .companyName(seller.getCompanyName())
                .companyContact(seller.getCompanyContact());

        addressRepository.findFirstByUserId(seller.getUser().getId())
                .ifPresent(address -> {

                    String fullAddress =
                            address.getAddressLine() + ", " +
                                    address.getCity() + ", " +
                                    address.getState() + ", " +
                                    address.getCountry() + " - " +
                                    address.getZipCode();

                    builder.companyAddress(fullAddress);

                });
        return builder.build();
    }

    @Override
    public Page<AdminCustomerResponseDto> getAllCustomers(int pageSize, int pageOffset, String sort, String email) {

        validatePagingAndSorting(pageSize, pageOffset, sort);
        String normalizedEmail = normalizeEmailFilter(email);
        Pageable pageable = PageRequest.of(pageOffset, pageSize, Sort.by(Sort.Direction.ASC,sort));

        Page<Customer> customers;

        if (normalizedEmail != null) {
            customers = customerRepository
                    .findByUserEmailContainingIgnoreCase(normalizedEmail, pageable);
        } else {
            customers = customerRepository.findAll(pageable);
        }
        return customers.map(this::convertCustomerToDto);
    }


    @Override
    public Page<AdminSellerResponseDto> getAllSellers(int pageSize, int pageOffset, String sort, String email) {

        validatePagingAndSorting(pageSize, pageOffset, sort);
        String normalizedEmail = normalizeEmailFilter(email);
        Pageable pageable = PageRequest.of(pageOffset, pageSize, Sort.by(Sort.Direction.ASC,sort));

        Page<Seller> sellers;
        if (normalizedEmail != null) {
            sellers = sellerRepository
                    .findByUserEmailContainingIgnoreCase(normalizedEmail, pageable);
        } else {
            sellers = sellerRepository.findAll(pageable);
        }

        return sellers.map(this::convertSellerToDto);
    }

    private void validatePagingAndSorting(int pageSize, int pageOffset, String sort) {

        if (pageSize <= 0 || pageSize > MAX_PAGE_SIZE) {
            throw new InvalidRequestException("exception.pagination.max.range");
        }
        if (pageOffset < 0) {
            throw new InvalidRequestException("exception.pagination.offset.negative");
        }
        if (sort == null || sort.isBlank() || !ALLOWED_SORT_FIELDS.contains(sort)) {
            throw new InvalidRequestException("exception.sort.invalid");
        }
    }

    private String normalizeEmailFilter(String email) {
        if (email == null) {
            return null;
        }
        String trimmedEmail = email.trim();
        return trimmedEmail.isEmpty() ? null : trimmedEmail;
    }

    @Override
    public void activateCustomer(UUID customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new CustomerNotFoundException(
                                messageResolver.getMessage("exception.customer.notFound.id", customerId)
                        )
                );
        User user = customer.getUser();
        if (user.isDeleted()) {
            throw new CustomerNotFoundException("exception.customer.accountMissing");
        }
        if (user.isActive()) {
            throw new CustomerAlreadyActiveException("exception.customer.alreadyActive");
        }
        user.setActive(true);
        userRepository.save(user);
        emailService.sendCustomerActivationEmail(user.getEmail());
    }

    @Override
    @Transactional
    public void deactivateCustomer(UUID customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new CustomerNotFoundException("exception.customer.notFound"));

        User user = customer.getUser();
        if (!user.isActive()) {
            return;
        }
        if (user.isDeleted()) {
            throw new CustomerAlreadyDeletedException("exception.customer.alreadyDeleted");
        }
        user.setActive(false);
        userRepository.save(user);
        emailService.sendCustomerDeactivationEmail(user.getEmail());
    }

    @Override
    @Transactional
    public void activateSeller(UUID sellerId) {

        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() -> new SellerNotFoundException(
                        messageResolver.getMessage("exception.seller.notFound.id", sellerId)
                ));
        User user = seller.getUser();
        if (user.isDeleted()) {
            throw new SellerNotFoundException("exception.seller.accountMissing");
        }
        if (user.isActive()) {
            throw new SellerAlreadyActiveException("exception.seller.alreadyActive");
        }
        user.setActive(true);
        userRepository.save(user);
        emailService.sendSellerActivationEmail(user.getEmail());
    }

    @Override
    @Transactional
    public void deactivateSeller(UUID sellerId) {

        Seller seller = sellerRepository.findById(sellerId)
                .orElseThrow(() ->
                        new SellerNotFoundException("exception.seller.notFound"));
        User user = seller.getUser();
        if (!user.isActive()) {
            return;
        }
        if (user.isDeleted()) {
            throw new SellerAlreadyDeletedException("exception.seller.alreadyDeleted");
        }
        user.setActive(false);
        userRepository.save(user);
        emailService.sendSellerDeactivationEmail(user.getEmail());
    }
}
