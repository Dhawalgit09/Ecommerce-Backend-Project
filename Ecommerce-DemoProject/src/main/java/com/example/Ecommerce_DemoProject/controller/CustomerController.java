package com.example.Ecommerce_DemoProject.controller;

import com.example.Ecommerce_DemoProject.dto.address.AddressUpdateRequestDto;
import com.example.Ecommerce_DemoProject.dto.address.CustomerAddressResponseDto;
import com.example.Ecommerce_DemoProject.dto.auth.ResendActivationRequestDto;
import com.example.Ecommerce_DemoProject.dto.auth.UpdatePasswordDto;
import com.example.Ecommerce_DemoProject.dto.common.ApiDataResponseDto;
import com.example.Ecommerce_DemoProject.dto.common.ApiResponseDto;
import com.example.Ecommerce_DemoProject.dto.customer.CustomerProfileResponseDto;
import com.example.Ecommerce_DemoProject.dto.customer.CustomerRegisterRequestDto;
import com.example.Ecommerce_DemoProject.dto.customer.UpdateCustomerProfileRequestDto;
import com.example.Ecommerce_DemoProject.exception.InvalidTokenException;
import com.example.Ecommerce_DemoProject.i18n.MessageResolver;
import com.example.Ecommerce_DemoProject.service.CustomerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/customer")
public class CustomerController {

    private final CustomerService customerService;
    private final MessageResolver messageResolver;

    public CustomerController(CustomerService customerService, MessageResolver messageResolver) {
        this.customerService = customerService;
        this.messageResolver = messageResolver;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponseDto> registerCustomer(
            @Valid @RequestBody CustomerRegisterRequestDto request
    ) {
        customerService.registerCustomer(request);
        ApiResponseDto response = ApiResponseDto.builder()
                .message(messageResolver.getMessage("success.customer.register"))
                .status(HttpStatus.CREATED.value())
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/activate")
    public ResponseEntity<ApiResponseDto> activateCustomer(@RequestParam String token) {
        customerService.activateCustomer(token);
        ApiResponseDto response = ApiResponseDto.builder()
                .message(messageResolver.getMessage("success.customer.activate"))
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/resendactivation")
    public ResponseEntity<ApiResponseDto> resendActivationLink(@Valid @RequestBody ResendActivationRequestDto request) {

        customerService.resendActivationLink(request.getEmail());

        ApiResponseDto response = ApiResponseDto.builder()
                .message(messageResolver.getMessage("success.customer.activation.resend"))
                .status(HttpStatus.OK.value())
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/profile")
    public ResponseEntity<CustomerProfileResponseDto> viewCustomerProfile(
            Authentication authentication
    ) {

        CustomerProfileResponseDto response =
                customerService.getCustomerProfile(authentication.getName());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/addresses")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<CustomerAddressResponseDto>> viewMyAddresses(
            Authentication authentication) {

        List<CustomerAddressResponseDto> addresses =
                customerService.viewMyAddresses(authentication);

        return ResponseEntity.ok(addresses);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PatchMapping(value = "/update-profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiDataResponseDto> updateCustomerProfile(
            @Valid @RequestPart("data") UpdateCustomerProfileRequestDto requestDto,
            @RequestPart(value = "image", required = false) MultipartFile image,
            Authentication authentication
    ) {

        String email = authentication.getName();

        List<String> updatedFields =
                customerService.updateCustomerProfile(email, requestDto, image);

        return ResponseEntity.ok(
                ApiDataResponseDto.builder()
                        .message(messageResolver.getMessage("success.profile.update"))
                        .data(updatedFields)
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PutMapping("/update-password")
    public ResponseEntity<ApiResponseDto> updatePassword(
            @Valid @RequestBody UpdatePasswordDto dto,
            Authentication authentication,
            HttpServletRequest request
    ) {

        String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new InvalidTokenException("exception.token.authorization.missing");
        }

        String token = authorizationHeader.substring(7);

        customerService.updatePassword(authentication.getName(), dto, token);

        return ResponseEntity.ok(
                ApiResponseDto.builder()
                        .message(messageResolver.getMessage("success.password.update"))
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/add-address")
    public ResponseEntity<ApiResponseDto> addAddress(
            @Valid @RequestBody AddressUpdateRequestDto dto,
            Authentication authentication
    ) {

        customerService.addAddress(dto, authentication.getName());

        return ResponseEntity.ok(
                ApiResponseDto.builder()
                        .message(messageResolver.getMessage("success.address.add"))
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @DeleteMapping("/delete-address/{addressId}")
    public ResponseEntity<ApiResponseDto> deleteAddress(
            @PathVariable UUID addressId,
            Authentication authentication
    ) {

        customerService.deleteAddress(addressId, authentication);

        return ResponseEntity.ok(
                ApiResponseDto.builder()
                        .message(messageResolver.getMessage("success.address.delete"))
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PutMapping("/update-address/{addressId}")
    public ResponseEntity<ApiResponseDto> updateAddress(
            @PathVariable UUID addressId,
            @Valid @RequestBody AddressUpdateRequestDto dto,
            Authentication authentication
    ) {

        customerService.updateAddress(addressId, dto, authentication);

        return ResponseEntity.ok(
                ApiResponseDto.builder()
                        .message(messageResolver.getMessage("success.address.update"))
                        .status(200)
                        .timestamp(LocalDateTime.now())
                        .build());
    }
}
